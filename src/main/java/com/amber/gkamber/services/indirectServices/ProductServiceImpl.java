package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.ProductCategoryDetails;
import com.amber.gkamber.dto.ProductCategoryResponse;
import com.amber.gkamber.dto.UploadProductRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductCategoryModel;
import com.amber.gkamber.models.ProductModel;
import com.amber.gkamber.repository.ProductCategoryRepository;
import com.amber.gkamber.repository.ProductRepository;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService{

   private final ProductRepository productRepository;
   private final ProductCategoryRepository productCategoryRepository;

   @Override
   public Optional<ProductModel> getProductById(Long id){
       return productRepository.findByIdAndDeleteFlagFalse(id);
   }

   @Override
   public ProductModel getProductByIdOrThrowException(Long id, String exceptionMessage) throws DataException {
       Optional<ProductModel> productModel = getProductById(id);
       return  productModel.orElseThrow(()->new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST));
   }

   @Override
   @Transactional
   public ProductModel save(ProductModel productModel){
        return productRepository.save(productModel);
   }

   @Override
   @Transactional
   public ProductCategoryModel saveProductCategory(String categoryName) throws DataException{
       if(categoryName.length() > 15) throw new DataException(GeneralConstants.ERROR, "Product category name should not exceed 15 characters", HttpStatus.INTERNAL_SERVER_ERROR);
       return productCategoryRepository.save(new ProductCategoryModel(null, categoryName, false, null));
   }

    @Override
    public Optional<ProductCategoryModel> getProductCategory(Long productCategoryId) {

       return productCategoryRepository.findByIdAndDeleteFlagFalse(productCategoryId);

    }

    /**
     * function to either update stock count to an existing ProductModel by id if productId is present or create a new Product if the productId is not present.
     *
     * @param uploadProductRequest The request containing product details.
     * @return saved ProductModel Instance.
     */
    @Transactional
    public ProductModel saveNewProductModelOrUpdateProductStockCount(UploadProductRequest uploadProductRequest) {

        ProductModel productModel = new ProductModel();

        if (!NullEmptyUtils.isNullOrZero(uploadProductRequest.getProductId())) {
            // Fetch an existing product and use it, or fall back to the new productModel
            Optional<ProductModel> productById = getProductById(uploadProductRequest.getProductId());
            productModel = productById.orElse(productModel);
        }

        if (NullEmptyUtils.isNull(productModel.getId())) { // If the uploaded product is entirely new
            productModel.setProductName(uploadProductRequest.getProductName());
            productModel.setProductDescription(uploadProductRequest.getProductDescription());
            productModel.setStockCount(uploadProductRequest.getStockCountToAdd());
            productModel.setCategory(getProductCategory(uploadProductRequest.getCategoryId()).orElse(null));
        } else { // If the product already exists, just add to the total stock
            productModel.setStockCount(productModel.getStockCount() + uploadProductRequest.getStockCountToAdd());
        }

        return save(productModel);
    }

    @Override
    @Transactional
    public ProductModel decrementTotalStockCountByAndSave(ProductModel productModel, Long countToSubtract) throws DataException {
        productModel.setStockCount(productModel.getStockCount() - countToSubtract);
        return save(productModel);
    }

    @Override
    @Transactional
    public ProductModel decrementTotalStockCountByAndSave(Long productId, Long countToSubtract) throws DataException {
        ProductModel productModel = getProductByIdOrThrowException(productId, "product not found");
        productModel.setStockCount(productModel.getStockCount() - countToSubtract);
        return save(productModel);
    }

    @Override
    @Transactional
    public ProductModel setTotalStockCountAndSave(ProductModel productModel, Long stockCountToSet){
        productModel.setStockCount(stockCountToSet);
        return  save(productModel);
    }

    @Override
    @Transactional
    public ProductModel incrementTotalStockByAndSave(ProductModel productModel, Long addCount) {
        productModel.setStockCount(productModel.getStockCount() + addCount);
        return save(productModel);
    }

    @Override
    public List<ProductCategoryModel> getProductCategories() throws DataException {
        try {
            return productCategoryRepository.findByDeleteFlagFalse();
        }catch (Exception e){
            log.error("Exception was caught while fetching product categories", e);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ProductCategoryResponse getProductCategoryResponse() throws DataException {
        try {
            List<ProductCategoryModel> productCategoryModels = getProductCategories();

            List<ProductCategoryDetails> categoryDetails = productCategoryModels.stream()
                    .map((ProductCategoryModel pc) -> ProductCategoryDetails.builder()
                            .id(pc.getId())
                            .categoryName(pc.getName())
                            .build())
                    .toList();

            return ProductCategoryResponse.builder()
                    .categoryDetailsList(categoryDetails)
                    .totalCount(categoryDetails.size())
                    .build();

        }catch (Exception e){
            log.error("Exception was caught while fetching product categories", e);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ProductCategoryDetails mapProductCategoryModelToProductCategoryDetails(ProductCategoryModel productCategoryModel) {
        return ProductCategoryDetails.builder()
                .id(productCategoryModel.getId())
                .categoryName(productCategoryModel.getName())
                .build();
    }

}
