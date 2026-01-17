package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.ProductDetails;
import com.amber.gkamber.dto.UploadProductRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductModel;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.models.UserModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public interface ProductVendorMapService {

    Optional<ProductVendorMapModel> getByProductAndVendor(Long productId, Long vendorId);

    @Transactional
    ProductVendorMapModel save(ProductVendorMapModel productVendorMapModel);

    CustomPageResponse<ProductDetails> getAllProductsByVendorId(Long vendorId, int pageNumber, int pageSize, boolean includeProductId);

    CustomPageResponse<ProductDetails> getEveryProductsOfEveryVendors(int pageNumber, int pageSize);

    Optional<ProductVendorMapModel> getByProductVendorMapModelId(Long productVendorMapModelId);

    ProductVendorMapModel getByProductVendorMapModelIdOrThrowException(Long productVendorMapModelId, String exceptionMessage) throws DataException;

    ProductVendorMapModel getWithLockByProductVendorMapModelIdOrThrowException(Long productVendorMapModelId, String exceptionMessage) throws DataException;

    Optional<ProductVendorMapModel> getByProductVendorMapModelIdWithLock(Long productVendorMapModelId);

    ProductDetails mapProductVendorMapModelToProductDetails(ProductVendorMapModel productVendorMapModel, boolean includeProductId);

    Resource serveProductImage(Long productVendorMapId, String imageFileName) throws DataException;

    void validateOwnerShipOrThrowException(UserModel userModel, ProductVendorMapModel productVendorMapModel, String exceptionMessage) throws DataException;

    @Transactional
    ProductVendorMapModel saveNewProductVendorMappingWithoutImages(
            ProductModel productModel,
            UploadProductRequest uploadProductRequest,
            UserModel loggedInUser) throws DataException;

    @Transactional
    ProductVendorMapModel addVendorStockAndSave(ProductVendorMapModel productVendorMapModel, long stockCountToAdd) throws DataException;

    @Transactional
    ProductVendorMapModel subtractVendorStockAndSave(ProductVendorMapModel productVendorMapModel, long stockCountToAdd) throws DataException;

    void checkStockAvailableOrThrowException(ProductVendorMapModel productVendorMapModel, Integer quantity) throws DataException;

    ProductVendorMapModel getProductVendorMapModelIfOwnerOrAdminElseThrowException(Long productVendorMapId, UserModel loggedInUser, String exceptionMessage) throws DataException;
}
