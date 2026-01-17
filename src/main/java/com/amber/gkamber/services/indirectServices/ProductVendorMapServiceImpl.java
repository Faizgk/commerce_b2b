package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.ProductDetails;
import com.amber.gkamber.dto.UploadProductRequest;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductModel;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.repository.ProductVendorMapRepository;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
class ProductVendorMapServiceImpl implements ProductVendorMapService {

    private final ProductVendorMapRepository productVendorMapRepository;
    private final ImageService imageService;
    private final PriceMarginService priceMarginService;


    @Override
    public Optional<ProductVendorMapModel> getByProductAndVendor(Long productId, Long vendorId) {
        return productVendorMapRepository.findByProduct_IdAndVendor_IdAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(productId, vendorId);
    }


    @Override
    @Transactional
    public ProductVendorMapModel save(ProductVendorMapModel productVendorMapModel) {
        return productVendorMapRepository.save(productVendorMapModel);
    }

    @Override
    public CustomPageResponse<ProductDetails> getAllProductsByVendorId(Long vendorId, int pageNumber, int pageSize, boolean includeProductId) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("updatedAt").descending());

        Page<ProductVendorMapModel> productVendorMapModels =  productVendorMapRepository.findByVendor_IdAndVendor_DeleteFlagFalseAndDeleteFlagFalse(vendorId, pageRequest);

        return CustomPageResponse.fromPage(productVendorMapModels, pvm-> mapProductVendorMapModelToProductDetails(pvm, includeProductId));
    }

    @Override
    public CustomPageResponse<ProductDetails> getEveryProductsOfEveryVendors(int pageNumber, int pageSize) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("stockCount")
                )
        );

        Page<ProductVendorMapModel> productVendorMapModelsPage =
                productVendorMapRepository.findByProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(pageRequest);

        return CustomPageResponse.fromPage(productVendorMapModelsPage,
                (productVendorMapModel) -> mapProductVendorMapModelToProductDetails(productVendorMapModel, GeneralConstants.INCLUDE_PROPERTY_ID_FALSE));

    }

    @Override
    public Optional<ProductVendorMapModel> getByProductVendorMapModelId(Long productVendorMapModelId) {

        return productVendorMapRepository.findByIdAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(productVendorMapModelId);
    }

    @Override
    public Optional<ProductVendorMapModel> getByProductVendorMapModelIdWithLock(Long productVendorMapModelId) {

        return productVendorMapRepository.findByIdWithLockAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(productVendorMapModelId);
    }


    @Override
    public ProductDetails mapProductVendorMapModelToProductDetails(ProductVendorMapModel productVendorMapModel, boolean includeProductId) {

        ProductDetails productDetails = new ProductDetails();
        if(includeProductId) productDetails.setProductId(productVendorMapModel.getProduct().getId());
        productDetails.setProductVendorMapId(productVendorMapModel.getId());
        productDetails.setProductName(productVendorMapModel.getProduct().getProductName());
        productDetails.setProductDescription(productVendorMapModel.getVendorSpecificProductDesc());
        productDetails.setProductCategory(productVendorMapModel.getProduct().getCategory().getName());
        productDetails.setStockCount(productVendorMapModel.getStockCount());
        try {
            List<String> imageFileNames = imageService.getImagesFileNames(productVendorMapModel);
            productDetails.setImageFileNames(imageFileNames);
            productDetails.setMainImageBase64(imageService.getMainImageAsBase64String(productVendorMapModel, imageFileNames));
        }catch (DataException e){
            log.error("failed to fetch image file names");
        }
        return productDetails;
    }

    @Override
    public Resource serveProductImage(Long productVendorMapId, String imageFileName) throws DataException {

        ProductVendorMapModel productVendorMapModel = getByProductVendorMapModelIdOrThrowException(productVendorMapId,"Product not found");

        return imageService.serveProductImage(productVendorMapModel, imageFileName);
    }

    @Override
    public void validateOwnerShipOrThrowException(UserModel vendor, ProductVendorMapModel productVendorMapModel, String exceptionMessage) throws DataException {
        if(!productVendorMapModel.getVendor().getId().equals(vendor.getId())){
            log.error("this product does not belong to the vendor specified");
            throw new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public ProductVendorMapModel getByProductVendorMapModelIdOrThrowException(Long productVendorMapModelId, String exceptionMessage) throws DataException {
        Optional<ProductVendorMapModel> productVendorMapModelOptional = getByProductVendorMapModelId(productVendorMapModelId);
        return productVendorMapModelOptional.orElseThrow(()->{
            log.error("productVendor Mapping for id : {} not found", productVendorMapModelId);
            return new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
        });
    }

    @Override
    public ProductVendorMapModel getWithLockByProductVendorMapModelIdOrThrowException(Long productVendorMapModelId, String exceptionMessage) throws DataException {
        Optional<ProductVendorMapModel> productVendorMapModelOptional = getByProductVendorMapModelIdWithLock(productVendorMapModelId);
        return productVendorMapModelOptional.orElseThrow(()->{
            log.error("productVendor Mapping for id : {} not found", productVendorMapModelId);
            return new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
        });
    }

    /**
     * this function creates a new product-vendor mapping and saves it in DB but without the product image path info.
     * makes sure the userModel is a valid vendor prior to calling this function
     * @param productModel The ProductModel instance.
     * @param uploadProductRequest The request with vendor-specific product details.
     * @param vendorUser The vendor uploading the product.
     * @return The saved ProductVendorMapModel.
     */
    @Transactional
    public ProductVendorMapModel saveNewProductVendorMappingWithoutImages(
            ProductModel productModel,
            UploadProductRequest uploadProductRequest,
            UserModel vendorUser) throws DataException {

        ProductVendorMapModel productVendorMapModel =
                getByProductAndVendor(productModel.getId(), vendorUser.getId())
                        .orElse(new ProductVendorMapModel());

        if(!NullEmptyUtils.isNull(productVendorMapModel.getId())){ //if the product vendor mapping exist already
            throw new DataException(GeneralConstants.ERROR, "This product is already associated with your vendor account", HttpStatus.BAD_REQUEST);
        }

        productVendorMapModel.setProduct(productModel);
        productVendorMapModel.setVendor(vendorUser);
        productVendorMapModel.setPriceMargin(priceMarginService.createProductMarginModel());
        productVendorMapModel.setProductPrice(uploadProductRequest.getProductPrice());
        productVendorMapModel.setVendorSpecificProductDesc(uploadProductRequest.getProductDescription());
        productVendorMapModel.setStockCount(
                NullEmptyUtils.isNull(uploadProductRequest.getStockCountToAdd())
                        ? 1
                        : uploadProductRequest.getStockCountToAdd());

        return save(productVendorMapModel);

    }

    @Transactional
    @Override
    public ProductVendorMapModel addVendorStockAndSave(ProductVendorMapModel productVendorMapModel, long stockCountToAdd) throws DataException {

        NullEmptyUtils.throwExceptionIfNullOrNegative(stockCountToAdd, "Stock count to add cannot be negative");

        long currentVendorStock = NullEmptyUtils.isNull(productVendorMapModel.getStockCount()) ? 0 : productVendorMapModel.getStockCount();

        productVendorMapModel.setStockCount(currentVendorStock + stockCountToAdd);
        return save(productVendorMapModel);

    }

    @Transactional
    @Override
    public ProductVendorMapModel subtractVendorStockAndSave(ProductVendorMapModel productVendorMapModel, long stockCountToSubtract) throws DataException {

        NullEmptyUtils.throwExceptionIfNullOrNegative(stockCountToSubtract, "Stock count to subtract cannot be negative");

        // Get the current vendor stock, defaulting to 0 if null.
        long currentVendorStock = NullEmptyUtils.isNull(productVendorMapModel.getStockCount()) ? 0 : productVendorMapModel.getStockCount();

        if (currentVendorStock < stockCountToSubtract) {
            throw new DataException(GeneralConstants.ERROR, "Cannot subtract more stock than available for this vendor.", HttpStatus.BAD_REQUEST);
        }

        productVendorMapModel.setStockCount(currentVendorStock - stockCountToSubtract);
        return save(productVendorMapModel);

    }

    @Override
    public void checkStockAvailableOrThrowException(ProductVendorMapModel productVendorMapModel, Integer quantity) throws DataException {
        if(productVendorMapModel.getStockCount() < quantity){
            throw new DataException(GeneralConstants.ERROR, "Insufficient stock available for this product", HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public ProductVendorMapModel getProductVendorMapModelIfOwnerOrAdminElseThrowException(Long productVendorMapId, UserModel loggedInUser, String exceptionMessage) throws DataException {
        ProductVendorMapModel productVendorMapModel = getByProductVendorMapModelIdOrThrowException(
                productVendorMapId, exceptionMessage
        );

        if (!loggedInUser.getRoleModel().getRoleName().equals(RoleEnum.ADMIN) && !productVendorMapModel.getVendor().getId().equals(loggedInUser.getId())) {
            throw new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
        }
        return productVendorMapModel;
    }


}
