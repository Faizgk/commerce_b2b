package com.amber.gkamber.services.directServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.*;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.services.indirectServices.AnalyticsService;
import com.amber.gkamber.services.indirectServices.OrderService;
import com.amber.gkamber.services.indirectServices.ProductVendorMapService;
import com.amber.gkamber.services.indirectServices.UserService;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.amber.gkamber.utils.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService{

    private final OrderService orderService;
    private final UserService userService;
    private final ProductVendorMapService productVendorMapService;
    private final AnalyticsService analyticsService;

    private static void validateUserAccess(UserModel loggedInUser, String logMessageIfInvalid) throws DataException {
        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("null user not allowed", loggedInUser);

        if (!RoleEnum.ADMIN.equals(loggedInUser.getRoleModel().getRoleName())){
            log.warn(logMessageIfInvalid);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.ACCESS_DENIED, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public CustomPageResponse<OrderDetails> getOrders(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get orders has been attempted by a non-admin user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.PAGE_NUMBER_OR_SIZE_INVALID, pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return orderService.getAllOrdersMappedToOrderDetailsPaginated(pageNumber, pageSize);
    }

    @Override
    public CustomPageResponse<OrderMarginDetails> getOrdersWithMarginDetails(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get margin details has been attempted by a non-admin user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.PAGE_NUMBER_OR_SIZE_INVALID, pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return orderService.getOrdersMarginDetailsMappedToProfitMarginDetailsPaginated(pageNumber, pageSize);
    }

    @Override
    public AnalyticsResponse getAnalytics(Long from, Long to, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get analytics was attempted by a non-admin user");
        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("from and to should represent valid dates in millis", from, to);
        return analyticsService.getAdminAnalytics(from, to);
    }

    @Override
    public CustomPageResponse<UserDetails> getAllVendors(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get all registered vendors was attempted by a non-admin user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.PAGE_NUMBER_OR_SIZE_INVALID, pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return userService.getUsersByRoleAsCustomPageResponse(RoleEnum.VENDOR, pageNumber, pageSize, GeneralConstants.INCLUDE_USER_ID_TRUE);
    }

    @Override
    public CustomPageResponse<UserDetails> getAllAffiliates(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "get all registered affiliates was attempted by a non-admin user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.PAGE_NUMBER_OR_SIZE_INVALID, pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return userService.getUsersByRoleAsCustomPageResponse(RoleEnum.AFFILIATE, pageNumber, pageSize, GeneralConstants.INCLUDE_USER_ID_TRUE);
    }

    @Override
    public CustomPageResponse<ProductDetails> getProductsList(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "get all products list (admin's) has been attempted by a non-admin user");

        NullEmptyUtils.isAnyNullOrEmptyOrZeroOrNegative("Page number and size must be valid", pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return productVendorMapService.getEveryProductsOfEveryVendors(pageNumber,pageSize);
    }

    @Override
    public CustomPageResponse<ProductDetails> getProductsListByVendor(Integer pageNumber, Integer pageSize, Long vendorId, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "get products of a vendor has been attempted by a non-admin user");

        NullEmptyUtils.isAnyNullOrEmptyOrZeroOrNegative("Page number and size must be valid", pageNumber, pageSize);

        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);

        return productVendorMapService.getAllProductsByVendorId(vendorId, pageNumber, pageSize, GeneralConstants.INCLUDE_PROPERTY_ID_TRUE);
    }

}
