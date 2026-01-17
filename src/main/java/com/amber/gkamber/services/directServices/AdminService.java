package com.amber.gkamber.services.directServices;

import com.amber.gkamber.dto.*;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import org.springframework.stereotype.Service;

@Service
public interface AdminService {

    CustomPageResponse<OrderDetails> getOrders(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    CustomPageResponse<OrderMarginDetails> getOrdersWithMarginDetails(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    AnalyticsResponse getAnalytics(Long from, Long to, UserModel loggedInUser) throws DataException;

    CustomPageResponse<UserDetails> getAllVendors(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    CustomPageResponse<UserDetails> getAllAffiliates(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    CustomPageResponse<ProductDetails> getProductsList(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException;

    CustomPageResponse<ProductDetails> getProductsListByVendor(Integer pageNumber, Integer pageSize, Long vendorId, UserModel loggedInUser) throws DataException;
}
