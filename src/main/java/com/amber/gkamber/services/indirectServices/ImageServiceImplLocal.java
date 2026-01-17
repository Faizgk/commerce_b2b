package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.UploadImagesResponse;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.utils.ImagePathUtil;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageServiceImplLocal implements ImageService {

    private final ImagePathUtil imagePathUtil;

    private final int maxRetries = 2;
    private final long retryDelayMillis = 1000; // 1 second

    /**
     * Uploads a list of images, handling retries, duplicates, and cleanup on failure.
     *
     * @param images The list of MultipartFile images to upload.
     * @param productVendorMapId The ID of the product-vendor mapping for folder naming.
     * @return The absolute path to the folder where images are stored.
     * @throws DataException If any image upload or file system operation fails.
     */
    @Override
    public UploadImagesResponse uploadImages(List<MultipartFile> images, Long productVendorMapId, Long productModelId) throws DataException {

        String imagesDirectoryPathString = imagePathUtil.buildFullDirectoryForVendorProductImages(productVendorMapId, productModelId);
        Path imagesDirectoryPath = Paths.get(imagesDirectoryPathString);

        // Map to keep track of uploaded files for cleanup in case of failure
        Map<String, Path> uploadedFiles = new HashMap<>();

        try {
            if(Files.exists(imagesDirectoryPath)){
                cleanProductImageDirectory(imagesDirectoryPath); //clean the directory for a fresh upload of product images
            }
            else {
                Files.createDirectories(imagesDirectoryPath);
            }

            int precedence = 1;
            for (MultipartFile file : images) {
                if (NullEmptyUtils.isAnyNullOrEmpty(file, file.getOriginalFilename())) continue;

                String finalFilename = getFinalFilename(file, precedence);

                if(NullEmptyUtils.isNullOrEmpty(finalFilename)){
                    throw new DataException(GeneralConstants.ERROR, "Invalid image file", HttpStatus.INTERNAL_SERVER_ERROR);
                }


                Path filePath = Paths.get(imagesDirectoryPathString, finalFilename);

                saveImageFile(file, filePath, uploadedFiles);
                precedence++;
            }

            return new UploadImagesResponse(imagePathUtil.getImageDirectoryWithoutRootInfo(productVendorMapId, productModelId), uploadedFiles);

        }
        catch (Exception e) {
            log.error("An image upload failed. Deleting all previously uploaded files for this product.", e);

            // Cleanup: Delete all files that were successfully uploaded before the failure
            cleanupUploadedFiles(uploadedFiles);

            if(e instanceof DataException de){
                throw de;
            }

            throw new DataException(GeneralConstants.ERROR, "Failed to upload images. Please try again.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String getFinalFilename(MultipartFile file, int precedence) throws DataException {

        String ogFileName = file.getOriginalFilename();

        if (ogFileName==null || !imagePathUtil.validateFileNameFormat(ogFileName)) {
            log.warn("Invalid or empty filename attempted for upload: {}", ogFileName);
            throw new DataException(GeneralConstants.ERROR, "Filename format invalid", HttpStatus.BAD_REQUEST);
        }

        String fileExtension = imagePathUtil.getFileExtensionFromFileNameInUpperCase(ogFileName);
        boolean fileExtensionValid = imagePathUtil.validateFileExtensionIsInSupportedImageFormatsFromFileExtension(fileExtension);

        if(!fileExtensionValid){
            log.error("file extension : {} is not allowed for image upload", fileExtension);
            throw new DataException(GeneralConstants.ERROR, "Image Format not supported", HttpStatus.BAD_REQUEST);
        }


        return UUID.randomUUID() + "_" + precedence + "." + fileExtension;
    }

    private void saveImageFile(MultipartFile file, Path filePath, Map<String, Path> uploadedFiles) throws IOException, DataException {
        boolean fileSaved = false;

        for (int i = 0; i <= maxRetries && !fileSaved; i++) {
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                fileSaved = true;
                uploadedFiles.put(filePath.getFileName().toString(), filePath);
            } catch (IOException e) {
                log.warn("IO Exception during file upload (retry {} of {}): {}", i + 1, maxRetries + 1, e.getMessage());
                if (i == maxRetries) {
                    throw e;
                }
                try {
                    Thread.sleep(retryDelayMillis);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    log.error("Thread interrupted during retry", e);
                    throw new DataException(GeneralConstants.ERROR, GeneralConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }
        }
    }

    @Override
    public void cleanupUploadedFiles(Map<String, ?> uploadedFiles) {

        for (Object uploadedFilePath : uploadedFiles.values()) {
            if(uploadedFilePath instanceof Path){
                try {
                    Files.deleteIfExists((Path) uploadedFilePath);
                    log.info("Deleted orphan file: {}", uploadedFilePath);
                } catch (IOException cleanupException) {
                    log.error("Failed to delete orphan file: {}", uploadedFilePath, cleanupException);
                }
            }
        }
    }

    /**
     * Deletes all files within a specified product image directory.
     *
     * @param directoryPath The path to the directory to be cleaned.
     */
    private void cleanProductImageDirectory(Path directoryPath) {
        try (Stream<Path> files = Files.list(directoryPath)) {
            files.forEach(file -> {
                try {
                    Files.delete(file);
                } catch (IOException e) {
                    log.error("Failed to delete existing file: {}", file, e);
                    // We choose to continue here as a single file deletion failure shouldn't stop the whole process.
                }
            });
        } catch (IOException e) {
            log.error("Failed to list files in directory: {}", directoryPath, e);
        }
    }


    @Override
    public Resource serveProductImage(ProductVendorMapModel productVendorMapModel, String imageFileName) throws DataException {

        // Use the ImagePathUtil to build the full, canonical path to the image.
        String imagesFolderPath = imagePathUtil.buildFullDirectoryForVendorProductImages(productVendorMapModel.getId(), productVendorMapModel.getProduct().getId());

        // The full path to the image file
        Path filePath = Paths.get(imagesFolderPath).resolve(imageFileName);

        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            log.error("Invalid file path: {}", e.getMessage());
            throw new DataException(GeneralConstants.ERROR, "Invalid file path.", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            log.error("Image file not found or not readable: {}", filePath);
            throw new DataException(GeneralConstants.ERROR, "Image not found.", HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public String getProductImageAsBase64String(ProductVendorMapModel productVendorMapModel, String imageFileName) throws DataException {

        // Use the ImagePathUtil to build the full, canonical path to the image.
        String imagesFolderPath = imagePathUtil.buildFullDirectoryForVendorProductImages(
                productVendorMapModel.getId(), productVendorMapModel.getProduct().getId());

        // The full path to the image file
        Path filePath = Paths.get(imagesFolderPath).resolve(imageFileName);

        try {
            if (Files.exists(filePath) && Files.isReadable(filePath)) {
                // Read file bytes
                byte[] fileBytes = Files.readAllBytes(filePath);

                // Encode to Base64
                return Base64.getEncoder().encodeToString(fileBytes);
            } else {
                log.error("Image file not found or not readable: {}", filePath);
                throw new DataException(GeneralConstants.ERROR, "Image not found.", HttpStatus.NOT_FOUND);
            }
        } catch (IOException e) {
            log.error("Error reading image file: {}", e.getMessage());
            throw new DataException(GeneralConstants.ERROR, "Error reading image file.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<String> getImagesFileNames(ProductVendorMapModel productVendorMapModel) throws DataException {

        // Use the ImagePathUtil to get the directory path
        String imagesFolderPath = imagePathUtil.buildFullDirectoryForVendorProductImages(productVendorMapModel.getId(), productVendorMapModel.getProduct().getId());

        Path directoryPath = Paths.get(imagesFolderPath);

        if (!Files.exists(directoryPath) || !Files.isDirectory(directoryPath)) {
            return Collections.emptyList();
        }

        try (Stream<Path> files = Files.list(directoryPath)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter( p -> imagePathUtil.validateFileExtensionIsInSupportedImageFormatsFromFileName(p.getFileName().toString()))
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .sorted() //sort lexicographically
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("Failed to list images in directory: {}", imagesFolderPath, e);
            throw new DataException(GeneralConstants.ERROR, "Failed to retrieve image list.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public String getMainImageAsBase64String(ProductVendorMapModel productVendorMapModel) throws DataException {
      
        List<String> imageFileNames = getImagesFileNames(productVendorMapModel);

        NullEmptyUtils.throwExceptionIfNullOrEmpty(imageFileNames, "No Product Image Found");

        return getProductImageAsBase64String(productVendorMapModel, imageFileNames.get(0));
    }

    /** use this overloaded getMainImageAsBase64String method if imageFileNames are already fetched and known **/
    @Override
    public String getMainImageAsBase64String(ProductVendorMapModel productVendorMapModel, List<String> imageFileNames) throws DataException {

        NullEmptyUtils.throwExceptionIfNullOrEmpty(imageFileNames, "No Product Image Found");

        return getProductImageAsBase64String(productVendorMapModel, imageFileNames.get(0));
    }

}