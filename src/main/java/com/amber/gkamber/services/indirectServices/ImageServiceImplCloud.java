package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.UploadImagesResponse;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.utils.ImagePathUtil;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.google.api.gax.paging.Page;
import com.google.cloud.storage.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Slf4j
@Primary //main implementation
public class ImageServiceImplCloud implements ImageService {

    private final ImagePathUtil imagePathUtil;
    private final Storage storage;
    private final String bucketName;

    public ImageServiceImplCloud(ImagePathUtil imagePathUtil,
                                 Storage storage,
                                 @Value("${gcp.bucket-name}") String bucketName) {
        this.imagePathUtil = imagePathUtil;
        this.storage = storage;
        this.bucketName = bucketName;
    }

    @Override
    public UploadImagesResponse uploadImages(List<MultipartFile> images, Long productVendorMapId, Long productModelId) throws DataException {

        String folderPrefix = imagePathUtil.buildFullDirectoryForVendorProductImages(productVendorMapId, productModelId);
        Map<String, String> uploadedFiles = new HashMap<>();

        try {
            cleanProductImageDirectory(folderPrefix); // Clean old images first

            int precedence = 1;
            for (MultipartFile file : images) {
                if (NullEmptyUtils.isAnyNullOrEmpty(file, file.getOriginalFilename())) continue;

                String finalFilename = getFinalFilename(file, precedence);
                String objectName = folderPrefix + "/" + finalFilename;

                saveImageFile(file, objectName, uploadedFiles);
                precedence++;
            }

            return new UploadImagesResponse(folderPrefix, uploadedFiles);

        } catch (Exception e) {
            log.error("GCS upload failed. Cleaning up uploaded objects...", e);
            cleanupUploadedFiles(uploadedFiles);

            if (e instanceof DataException de) throw de;
            throw new DataException(GeneralConstants.ERROR, "Failed to upload images to GCS.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String getFinalFilename(MultipartFile file, int precedence) throws DataException {
        String ogFileName = file.getOriginalFilename();

        if (ogFileName == null || !imagePathUtil.validateFileNameFormat(ogFileName)) {
            throw new DataException(GeneralConstants.ERROR, "Filename format invalid", HttpStatus.BAD_REQUEST);
        }

        String fileExtension = imagePathUtil.getFileExtensionFromFileNameInUpperCase(ogFileName);
        boolean valid = imagePathUtil.validateFileExtensionIsInSupportedImageFormatsFromFileExtension(fileExtension);

        if (!valid) {
            throw new DataException(GeneralConstants.ERROR, "Image format not supported", HttpStatus.BAD_REQUEST);
        }

        return UUID.randomUUID() + "_" + precedence + "." + fileExtension;
    }

    private void saveImageFile(MultipartFile file, String objectName, Map<String, String> uploadedFiles) throws IOException, DataException {
        boolean fileSaved = false;

        int maxRetries = 2;
        for (int i = 0; i <= maxRetries && !fileSaved; i++) {
            try {
                BlobId blobId = BlobId.of(bucketName, objectName);
                BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                        .setContentType(URLConnection.guessContentTypeFromName(file.getOriginalFilename()))
                        .build();

                storage.create(blobInfo, file.getBytes());
                uploadedFiles.put(objectName, objectName);
                fileSaved = true;

            } catch (StorageException | IOException e) {
                log.warn("Retry {}/{} failed for file upload to GCS: {}", i + 1, maxRetries + 1, e.getMessage());
                if (i == maxRetries) throw e;

                try {
                    // 1 second
                    long retryDelayMillis = 1000;
                    Thread.sleep(retryDelayMillis);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new DataException(GeneralConstants.ERROR, "Thread interrupted during upload retry", HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }
        }
    }

    @Override
    public void cleanupUploadedFiles(Map<String, ?> uploadedFiles) {
        for (String key : uploadedFiles.keySet()) {
            try {
                storage.delete(BlobId.of(bucketName, key));
                log.info("Deleted orphaned GCS file: {}", key);
            } catch (StorageException e) {
                log.error("Failed to delete GCS object: {}", key, e);
            }
        }
    }

    private void cleanProductImageDirectory(String folderPrefix) {
        try {
            Page<Blob> blobs = storage.list(bucketName, Storage.BlobListOption.prefix(folderPrefix + "/"));
            for (Blob blob : blobs.iterateAll()) {
                storage.delete(blob.getBlobId());
            }
            log.info("Cleaned GCS directory: {}", folderPrefix);
        } catch (StorageException e) {
            log.error("Failed to clean GCS directory: {}", folderPrefix, e);
        }
    }

    @Override
    public String getProductImageAsBase64String(ProductVendorMapModel model, String imageFileName) throws DataException {
        String objectName = imagePathUtil.buildFullDirectoryForVendorProductImages(model.getId(), model.getProduct().getId()) + "/" + imageFileName;

        try {
            Blob blob = storage.get(BlobId.of(bucketName, objectName));
            if (blob == null || !blob.exists()) {
                throw new DataException(GeneralConstants.ERROR, "Image not found in GCS", HttpStatus.NOT_FOUND);
            }

            byte[] bytes = blob.getContent();
            return Base64.getEncoder().encodeToString(bytes);

        } catch (StorageException e) {
            log.error("Error reading GCS image: {}", e.getMessage());
            throw new DataException(GeneralConstants.ERROR, "Error reading image from GCS.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public List<String> getImagesFileNames(ProductVendorMapModel model) throws DataException {
        String prefix = imagePathUtil.buildFullDirectoryForVendorProductImages(model.getId(), model.getProduct().getId());

        try {
            Page<Blob> blobs = storage.list(bucketName, Storage.BlobListOption.prefix(prefix + "/"));
            return StreamSupport.stream(blobs.iterateAll().spliterator(), false)
                    .map(Blob::getName)
                    .filter(imagePathUtil::validateFileExtensionIsInSupportedImageFormatsFromFileName)
                    .map(k -> k.substring(k.lastIndexOf('/') + 1))
                    .sorted()
                    .collect(Collectors.toList());

        } catch (StorageException e) {
            log.error("Failed to list GCS images: {}", e.getMessage());
            throw new DataException(GeneralConstants.ERROR, "Failed to retrieve GCS image list.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public String getMainImageAsBase64String(ProductVendorMapModel model) throws DataException {
        List<String> fileNames = getImagesFileNames(model);
        NullEmptyUtils.throwExceptionIfNullOrEmpty(fileNames, "No Product Image Found");
        return getProductImageAsBase64String(model, fileNames.get(0));
    }

    @Override
    public String getMainImageAsBase64String(ProductVendorMapModel model, List<String> fileNames) throws DataException {
        NullEmptyUtils.throwExceptionIfNullOrEmpty(fileNames, "No Product Image Found");
        return getProductImageAsBase64String(model, fileNames.get(0));
    }

    @Override
    public Resource serveProductImage(ProductVendorMapModel model, String imageFileName) throws DataException {
        String objectName = imagePathUtil.buildFullDirectoryForVendorProductImages(model.getId(), model.getProduct().getId()) + "/" + imageFileName;

        try {
            Blob blob = storage.get(BlobId.of(bucketName, objectName));
            if (blob == null || !blob.exists()) {
                throw new DataException(GeneralConstants.ERROR, "Image not found.", HttpStatus.NOT_FOUND);
            }

            // Generate a signed URL valid for 1 hour
            URL signedUrl = blob.signUrl(1, TimeUnit.HOURS, Storage.SignUrlOption.withV4Signature());
            return new UrlResource(signedUrl);

        } catch (Exception e) {
            log.error("Failed to serve GCS image: {}", e.getMessage());
            throw new DataException(GeneralConstants.ERROR, "Failed to serve image from GCS", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
