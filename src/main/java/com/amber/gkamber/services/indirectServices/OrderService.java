package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.OrderDetails;
import com.amber.gkamber.dto.OrderMarginDetails;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.OrderModel;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.projections.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public interface OrderService {

    @Transactional
    OrderModel createOrderAndSave(ProductVendorMapModel productVendorMapModel, Integer quantity, String idempotencyKey, String address, String phonePrimary, String phoneSecondary, String postalCode, OrderEnum status, UserModel loggedInUser);

    @Transactional
    OrderModel save(OrderModel orderModel);

    void throwExceptionIfIdempotencyKeyExists(String idempotencykey, String exceptionMessage) throws DataException;

    CustomPageResponse<OrderDetails> getAllOrdersMappedToOrderDetailsPaginated(int pageNumber, int pageSize);

    CustomPageResponse<OrderDetails> getOrdersOfAUserMappedToOrderDetailsPaginated(int pageNumber, int pageSize, UserModel loggedInUser);

    CustomPageResponse<OrderMarginDetails> getOrdersMarginDetailsMappedToProfitMarginDetailsPaginated(int pageNumber, int pageSize);

    OrderDetails markOrderAsComplete(Long orderId, UserModel loggedInUser) throws DataException;

    OrderModel getOrderByIdOrElseThrowException(Long orderId) throws DataException;

    OrderModel getOrderByIdAndStatusOrElseThrowException(Long orderId, OrderEnum orderStatus) throws DataException;

    CustomPageResponse<OrderDetails> getOrdersToAVendor(UserModel loggedInVendor, Integer pageNumber, Integer pageSize, OrderEnum orderStatus);

    OrderDetails markOrderAsShipped(Long orderId, UserModel loggedInUser) throws DataException;

    Long getCountOfOrdersByOrderStatus(OrderEnum orderStatus);

    List<OrdersCountByStatus> getCountOfOrdersGroupedByStatuses(long from, long to);

    List<TopAffiliateProjection> getTopAffiliatesBetweenDates(long from, long to, int rowCount);

    List<TopVendorProjection> getTopVendorsBetweenDates(long from, long to, int rowCount);

    List<TopCategoryProjection> getTopCategoriesSoldBetweenDates(long from, long to, int rowCount);

    List<TopProductProjection> getTopProductsSoldBetweenDates(long from, long to, int rowCount);
}
