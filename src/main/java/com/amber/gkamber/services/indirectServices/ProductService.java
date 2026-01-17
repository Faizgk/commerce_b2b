package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.ProductCategoryDetails;
import com.amber.gkamber.dto.ProductCategoryResponse;
import com.amber.gkamber.dto.UploadProductRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductCategoryModel;
import com.amber.gkamber.models.ProductModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public interface ProductService {
    Optional<ProductModel> getProductById(Long id);

    ProductModel getProductByIdOrThrowException(Long id, String exceptionMessage) throws DataException;

    @Transactional
    ProductModel save(ProductModel productModel);

    @Transactional
    ProductCategoryModel saveProductCategory(String categoryName) throws DataException;

    Optional<ProductCategoryModel> getProductCategory(Long productCategoryId);

    @Transactional
    ProductModel saveNewProductModelOrUpdateProductStockCount(UploadProductRequest uploadProductRequest);

    ProductModel decrementTotalStockCountByAndSave(ProductModel productModel, Long countToSubtract) throws DataException;

    ProductModel decrementTotalStockCountByAndSave(Long productId, Long countToSubtract) throws DataException;

    @Transactional
    ProductModel setTotalStockCountAndSave(ProductModel productModel, Long stockCountToSet);

    ProductModel incrementTotalStockByAndSave(ProductModel product, Long addCount);

    List<ProductCategoryModel> getProductCategories() throws DataException;

    ProductCategoryResponse getProductCategoryResponse() throws DataException;

    ProductCategoryDetails mapProductCategoryModelToProductCategoryDetails(ProductCategoryModel productCategoryModel);
}
