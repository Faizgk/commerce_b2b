package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.OrderDetails;
import com.amber.gkamber.dto.OrderMarginDetails;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.*;
import com.amber.gkamber.projections.*;
import com.amber.gkamber.repository.OrderRepository;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public OrderModel createOrderAndSave(ProductVendorMapModel productVendorMapModel, Integer quantity, String idempotencyKey, String address, String phonePrimary, String phoneSecondary, String postalCode, OrderEnum status, UserModel loggedInUser) {

        OrderModel orderModel = OrderModel.builder()
                .productVendorMapModel(productVendorMapModel)
                .orderedBy(loggedInUser)
                .idempotencyKey(idempotencyKey)
                .quantity(quantity)
                .productOrderPrice(productVendorMapModel.getProductPrice())
                .address(address)
                .phonePrimary(phonePrimary)
                .phoneSecondary(phoneSecondary)
                .postalCode(postalCode)
                .orderStatus(status)
                .build();

        return save(orderModel);
    }

    @Override
    @Transactional
    public OrderModel save(OrderModel orderModel){
        return  orderRepository.save(orderModel);
    }

    @Override
    public void throwExceptionIfIdempotencyKeyExists(String idempotencyKey, String exceptionMessage) throws DataException {
        if(orderRepository.existsByIdempotencyKeyAndDeleteFlagFalse(idempotencyKey)) {
            log.error(exceptionMessage);
            throw new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public CustomPageResponse<OrderDetails> getAllOrdersMappedToOrderDetailsPaginated(int pageNumber, int pageSize) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());

        Page<OrderModel> orderModelsPage = orderRepository.findByDeleteFlagFalse(pageRequest);

        return CustomPageResponse.fromPage(orderModelsPage, this::mapOrderModelToOrderDetails);

    }

    @Override
    public CustomPageResponse<OrderDetails> getOrdersOfAUserMappedToOrderDetailsPaginated(int pageNumber, int pageSize, UserModel loggedInUser) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);

        Page<OrderModel> orderModelsPage = orderRepository.findByOrderedByAndDeleteFlagFalseSortedByOrderStatuses(loggedInUser.getId(),pageRequest);

        return CustomPageResponse.fromPage(orderModelsPage, this::mapOrderModelToOrderDetails);

    }
    @Override
    public CustomPageResponse<OrderMarginDetails> getOrdersMarginDetailsMappedToProfitMarginDetailsPaginated(int pageNumber, int pageSize) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());

        Page<OrderModel> orderModelsPage = orderRepository.findByDeleteFlagFalse(pageRequest);

        return CustomPageResponse.fromPage(orderModelsPage, this::mapOrderModelToProfitMarginDetails);

    }

    @Override
    public OrderDetails markOrderAsComplete(Long orderId, UserModel loggedInUser) throws DataException {

        OrderModel orderModel = getOrderByIdOrElseThrowException(orderId);
        orderModel.setOrderStatus(OrderEnum.COMPLETED);
        orderModel = save(orderModel);
        return mapOrderModelToOrderDetails(orderModel);
    }

    @Override
    public OrderModel getOrderByIdOrElseThrowException(Long orderId) throws DataException {
        return orderRepository.findByIdAndDeleteFlagFalse(orderId)
                .orElseThrow(()->new DataException(GeneralConstants.ERROR, "Order not found", HttpStatus.BAD_REQUEST));
    }

    @Override
    public OrderModel getOrderByIdAndStatusOrElseThrowException(Long orderId, OrderEnum orderStatus) throws DataException {
        return orderRepository.findByIdAndDeleteFlagFalseAndOrderStatus(orderId, orderStatus)
                .orElseThrow(()->new DataException(GeneralConstants.ERROR, "Order not found", HttpStatus.BAD_REQUEST));
    }


    @Override
    public CustomPageResponse<OrderDetails> getOrdersToAVendor(UserModel loggedInVendor, Integer pageNumber, Integer pageSize, OrderEnum orderStatus) {

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(
                Sort.Order.desc("updatedAt"),
                Sort.Order.desc("createdAt"))
        );

        Page<OrderModel> orderModelPage = NullEmptyUtils.isNull(orderStatus)
                        ? orderRepository.findByProductVendorMapModel_Vendor_IdAndDeleteFlagFalse(loggedInVendor.getId(), pageRequest)
                        : orderRepository.findByProductVendorMapModel_Vendor_IdAndOrderStatusAndDeleteFlagFalse(loggedInVendor.getId(), orderStatus, pageRequest);

        return CustomPageResponse.fromPage(orderModelPage, this::mapOrderModelToOrderDetails);
    }

    @Override
    public OrderDetails markOrderAsShipped(Long orderId, UserModel loggedInUser) throws DataException {
        OrderModel orderModel = getOrderByIdAndStatusOrElseThrowException(orderId, OrderEnum.PENDING);
        orderModel.setOrderStatus(OrderEnum.SHIPPED);
        orderModel = save(orderModel);
        return mapOrderModelToOrderDetails(orderModel);
    }

    @Override
    public Long getCountOfOrdersByOrderStatus(OrderEnum orderStatus) {
        return orderRepository.countByOrderStatus(orderStatus);
    }

    @Override
    public List<OrdersCountByStatus> getCountOfOrdersGroupedByStatuses(long from, long to){
        return orderRepository.countOrdersGroupedByStatusBetweenDates(from, to, GeneralConstants.SHIPPING_PRICE);
    }

    @Override
    public List<TopAffiliateProjection> getTopAffiliatesBetweenDates(long from, long to, int rowCount){
        PageRequest pageRequest = PageRequest.of(0, rowCount);
        return orderRepository.findTopAffiliatesBetweenDates(from, to, pageRequest);
    }

    @Override
    public List<TopVendorProjection> getTopVendorsBetweenDates(long from, long to, int rowCount){
        PageRequest pageRequest = PageRequest.of(0, rowCount);
        return orderRepository.findTopVendorsBetweenDates(from, to, GeneralConstants.SHIPPING_PRICE, pageRequest);
    }

    @Override
    public List<TopCategoryProjection> getTopCategoriesSoldBetweenDates(long from, long to, int rowCount) {
        PageRequest pageRequest = PageRequest.of(0, rowCount);
        return orderRepository.findTopCategoriesSoldBetweenDates(from, to, GeneralConstants.SHIPPING_PRICE, pageRequest);
    }

    @Override
    public List<TopProductProjection> getTopProductsSoldBetweenDates(long from, long to, int rowCount) {
        PageRequest pageRequest = PageRequest.of(0, rowCount);
        return orderRepository.findTopProductsSoldBetweenDates(from, to, GeneralConstants.SHIPPING_PRICE ,pageRequest);
    }

    private OrderDetails mapOrderModelToOrderDetails(OrderModel orderModel){

        ProductVendorMapModel productVendorMapModel = orderModel.getProductVendorMapModel();
        ProductModel productModel = productVendorMapModel.getProduct();
        UserModel vendor = productVendorMapModel.getVendor();
        UserModel affiliate = orderModel.getOrderedBy();

        return OrderDetails.builder()
                .orderId(orderModel.getId())
                .orderStatus(orderModel.getOrderStatus())
                .createdAt(orderModel.getCreatedAt())
                .updatedAt(orderModel.getUpdatedAt())
                .quantity(orderModel.getQuantity())
                .address(orderModel.getAddress())
                .postalCode(orderModel.getPostalCode())
                .phonePrimary(orderModel.getPhonePrimary())
                .phoneSecondary(orderModel.getPhoneSecondary())
                .productId(productModel.getId())
                .productName(productModel.getProductName())
                .productVendorMapId(productVendorMapModel.getId())
                .orderProductPrice(orderModel.getProductOrderPrice())
                .vendorUserId(vendor.getId())
                .vendorName(vendor.getUserName())
                .affiliateUserId(affiliate.getId())
                .affiliateName(affiliate.getUserName())
                .build();
    }

    private OrderMarginDetails mapOrderModelToProfitMarginDetails(OrderModel orderModel){

        ProductVendorMapModel productVendorMapModel = orderModel.getProductVendorMapModel();
        PriceMarginModel priceMarginModel = productVendorMapModel.getPriceMargin();

        BigDecimal orderPrice  = orderModel.getProductOrderPrice();

        Integer adminsCutPercentage = priceMarginModel.getAdminsCutPercentage();
        Integer affiliatesCutPercentage = priceMarginModel.getAffiliatesCutPercentage();

        BigDecimal adminsCut = BigDecimal.valueOf(adminsCutPercentage)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        BigDecimal affiliatesCut = BigDecimal.valueOf(affiliatesCutPercentage)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        BigDecimal adminProfit = orderPrice.multiply(adminsCut).setScale(2, RoundingMode.HALF_UP);
        BigDecimal affiliateProfit = orderPrice.multiply(affiliatesCut).setScale(2, RoundingMode.HALF_UP);

        OrderMarginDetails orderMarginDetails = new OrderMarginDetails();
        orderMarginDetails.setOrderDetails(mapOrderModelToOrderDetails(orderModel));
        orderMarginDetails.setAdminCutPercentage(adminsCutPercentage);
        orderMarginDetails.setAffiliateCutPercentage(affiliatesCutPercentage);
        orderMarginDetails.setAdminProfit(adminProfit);
        orderMarginDetails.setAffiliateProfit(affiliateProfit);

        return orderMarginDetails;
    }
}
