package com.amber.gkamber.services.directServices;

import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.OrderDetails;
import com.amber.gkamber.dto.OrderRequest;
import com.amber.gkamber.dto.ProductDetails;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.core.io.Resource;

public interface AffiliateService {

    CustomPageResponse<ProductDetails> getProductsList(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    ProductDetails getProductDetailsById(Long productVendorMapId, UserModel loggedInUser) throws DataException;

    ProductDetails placeOrder(Long productVendorMapId, OrderRequest orderRequest, UserModel loggedInUser) throws DataException;

    Resource serveProductImage(Long productVendorMapId, String imageName) throws DataException;

    CustomPageResponse<OrderDetails> getOrders(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    OrderDetails markOrderAsComplete(Long orderId, UserModel loggedInUser) throws DataException;
}
