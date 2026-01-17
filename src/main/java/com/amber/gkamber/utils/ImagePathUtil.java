package com.amber.gkamber.utils;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.exceptions.DataException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ImagePathUtil {
    private final String imageUploadBasePath;

    @Autowired
    ImagePathUtil( @Value("${image.upload.path-cloud}") String imageUploadBasePath){
        this.imageUploadBasePath = imageUploadBasePath;
    }

    public String getBasePath(){
        return imageUploadBasePath;
    }

    public String buildFullDirectoryForVendorProductImages(Long productVendorMapModelId, Long productModelId){
        return imageUploadBasePath
                +"/"+productVendorMapModelId
                +"/"+productModelId;
    }

    public String getImageDirectoryWithoutRootInfo(Long productVendorMapModelId, Long productModelId){
        return productVendorMapModelId
                +"/"+productModelId;
    }

    /**
     * Validates the image file extension and returns the correct content type.
     * The method is case-insensitive and provides a more comprehensive mapping.
     *
     * @param imageName The name of the image file.
     * @return The correct content type string if the file is valid, otherwise throws custom DataException.
     */
    public String validateImageFileExtensionAndReturnContentType(String imageName) throws DataException {

        // Find the last dot to get the extension
        String fileExtension = Optional.ofNullable(imageName)
                .filter(name -> name.lastIndexOf('.') != -1)
                .map(name -> name.substring(name.lastIndexOf('.') + 1).toUpperCase())
                .orElse(null);

        if (NullEmptyUtils.isNullOrEmpty(fileExtension) || !GeneralConstants.SUPPORTED_IMAGE_FORMATS.contains(fileExtension)) {
            throw new DataException(GeneralConstants.ERROR, "Invalid fileName or file format", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return GeneralConstants.IMAGE_FORMATS_TO_CONTENT_TYPE.get(fileExtension);
    }

    public String getFileExtensionFromFileNameInUpperCase(String fileName){
        return fileName.substring(fileName.lastIndexOf(".")+1).toUpperCase();
    }

    public boolean validateFileExtensionIsInSupportedImageFormatsFromFileName(String fileName){
        return GeneralConstants.SUPPORTED_IMAGE_FORMATS.contains(fileName.substring(fileName.lastIndexOf(".")+1).toUpperCase());
    }

    public boolean validateFileExtensionIsInSupportedImageFormatsFromFileExtension(String fileExtension){
        return GeneralConstants.SUPPORTED_IMAGE_FORMATS.contains(fileExtension.toUpperCase());
    }

    public boolean validateFileNameFormat(String fileName){
        int indexOfDot = fileName == null
                ? -1
                : fileName.lastIndexOf('.');

        return indexOfDot > 0 && indexOfDot != fileName.length() - 1;
    }


}
