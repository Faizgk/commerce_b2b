package com.amber.gkamber.services.directServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.CustomPageResponse;
import com.amber.gkamber.dto.OrderDetails;
import com.amber.gkamber.dto.OrderRequest;
import com.amber.gkamber.dto.ProductDetails;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.services.indirectServices.NotificationService;
import com.amber.gkamber.services.indirectServices.OrderService;
import com.amber.gkamber.services.indirectServices.ProductVendorMapService;
import com.amber.gkamber.services.indirectServices.UserService;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.amber.gkamber.utils.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AffiliateServiceImpl implements AffiliateService{

    private final ProductVendorMapService productVendorMapService;
    private final OrderService orderService;
    private final UserService userService;
    private final NotificationService notificationService;


    private static void validateUserAccess(UserModel loggedInUser, String logMessageIfInvalid) throws DataException {
        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("null user not allowed", loggedInUser);

        if (!Arrays.asList(RoleEnum.AFFILIATE, RoleEnum.ADMIN).contains(loggedInUser.getRoleModel().getRoleName())){
            log.warn(logMessageIfInvalid);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.ACCESS_DENIED, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public CustomPageResponse<ProductDetails> getProductsList(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get all products list has been attempted to fetch by a non-affiliate user");

        NullEmptyUtils.isAnyNullOrEmptyOrZeroOrNegative("Page number and size must be valid", pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return productVendorMapService.getEveryProductsOfEveryVendors(pageNumber,pageSize);

    }

    @Override
    public ProductDetails getProductDetailsById(Long productVendorMapId, UserModel loggedInUser) throws DataException {
         validateUserAccess(loggedInUser, "get product details by id api for affiliates has been attempted to fetch by a non-affiliate user");
         ProductVendorMapModel productVendorMapModel = productVendorMapService.getByProductVendorMapModelIdOrThrowException(productVendorMapId, "Product not found");
         return  productVendorMapService.mapProductVendorMapModelToProductDetails(productVendorMapModel, GeneralConstants.INCLUDE_PROPERTY_ID_FALSE);
    }

    @Override
    @Transactional
    public ProductDetails placeOrder(Long productVendorMapId, OrderRequest orderRequest, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "order placement has been attempted by a non-affiliate user");

        NullEmptyUtils.throwExceptionIfNullOrZeroOrNegative(productVendorMapId, "valid productVendorMapId must be provided");

        orderRequest.validateInputs();

        String idempotencyKey = orderRequest.getIdemPotencyKey();

        orderService.throwExceptionIfIdempotencyKeyExists(idempotencyKey, "This order has already been placed");

        ProductVendorMapModel productVendorMapModel = productVendorMapService.getWithLockByProductVendorMapModelIdOrThrowException(productVendorMapId, GeneralConstants.PRODUCT_NOT_FOUND);

        Integer quantity = orderRequest.getQuantity();

        productVendorMapService.checkStockAvailableOrThrowException(productVendorMapModel, quantity);

        productVendorMapModel = productVendorMapService.subtractVendorStockAndSave(productVendorMapModel, quantity);

        orderService.createOrderAndSave(productVendorMapModel, quantity, idempotencyKey, orderRequest.getAddress(), orderRequest.getPhonePrimary(), orderRequest.getPhoneSecondary(), orderRequest.getPostalCode(), OrderEnum.PENDING, loggedInUser);

        ProductDetails productDetails =  productVendorMapService.mapProductVendorMapModelToProductDetails(productVendorMapModel, true);

        Map<String, String> extraDataToSend = Map.of(GeneralConstants.NOTIFICATION_TYPE, GeneralConstants.NEW_ORDER_ALERT);

        notificationService.notifyUserByUserModel(productVendorMapModel.getVendor(), "NEW ORDER !", "You have an  order for product : "+productDetails.getProductName()+ "placed by "+loggedInUser.getUserName(), extraDataToSend);

        return productDetails;

    }

    @Override
    public Resource serveProductImage(Long productVendorMapId, String imageName) throws DataException {

        return  productVendorMapService.serveProductImage(productVendorMapId, imageName);
    }

    @Override
    public CustomPageResponse<OrderDetails> getOrders(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "view orders has been attempted by a non-affiliate user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("Page number and size must be a positive integer", pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return orderService.getOrdersOfAUserMappedToOrderDetailsPaginated(pageNumber, pageSize, loggedInUser);

    }

    @Override
    public OrderDetails markOrderAsComplete(Long orderId, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "mark order as complete was attempted by a non-affiliate user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("a valid order id must be provided", orderId);

        orderService.markOrderAsComplete(orderId, loggedInUser);

        return null;
    }
}
