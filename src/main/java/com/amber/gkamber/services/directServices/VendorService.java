package com.amber.gkamber.services.directServices;

import com.amber.gkamber.dto.*;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public interface VendorService {
    @Transactional
    String uploadProduct(UploadProductRequest uploadProductRequest, UserModel loggedInUser) throws DataException;

    @Transactional
    String editVendorSpecificProductDesc(Long productVendorMapId, String productDescription, UserModel loggedInUser) throws DataException;

    @Transactional
    String deleteProductVendorMapping(Long productVendorMapId, UserModel loggedInUser) throws DataException;

    @Transactional
    String addVendorStock(Long productVendorMapId, UserModel loggedInUser, Long addCount) throws DataException;

    @Transactional
    String subtractVendorStock(Long productVendorMapId, UserModel loggedInUser, Long addCount) throws DataException;

    @Transactional
    ProductCategoryDetails createCategory(String category, UserModel loggedInUser) throws DataException;

    CustomPageResponse<ProductDetails> getVendorProducts(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    ProductDetails getProductDetails(UserModel loggedInUser, Long productVendorMapId) throws DataException;

    ProductCategoryResponse getCategories(UserModel loggedInUser) throws DataException;

    CustomPageResponse<OrderDetails> getOrders(UserModel loggedInUser, Integer pageNumber, Integer pageSize, OrderEnum orderStatus) throws DataException;

    OrderDetails markOrderAsShipped(Long orderId, UserModel loggedInUser) throws DataException;
}
