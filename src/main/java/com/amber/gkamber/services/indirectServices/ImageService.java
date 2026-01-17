package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.UploadImagesResponse;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductVendorMapModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Service
public interface ImageService {

    UploadImagesResponse uploadImages(List<MultipartFile> images, Long productVendorMapId, Long productModelId) throws DataException;

    void cleanupUploadedFiles(Map<String, ?> uploadedFiles);

    Resource serveProductImage(ProductVendorMapModel productVendorMapModel, String imagePath) throws DataException;

    String getProductImageAsBase64String(ProductVendorMapModel productVendorMapModel, String imageFileName) throws DataException;

    List<String> getImagesFileNames(ProductVendorMapModel productVendorMapModel) throws DataException;

    String getMainImageAsBase64String(ProductVendorMapModel productVendorMapModel) throws DataException;

    /** use this overloaded getMainImageAsBase64String method if imageFileNames are already fetched and known **/
    String getMainImageAsBase64String(ProductVendorMapModel productVendorMapModel, List<String> imageFileNames) throws DataException;
}
