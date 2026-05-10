package com.amber.gkamber.services.directServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.*;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.models.ProductCategoryModel;
import com.amber.gkamber.models.ProductModel;
import com.amber.gkamber.models.ProductVendorMapModel;
import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.services.indirectServices.*;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.amber.gkamber.utils.PageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService{

    private final ProductService productService;
    private final ImageService imageService;
    private final ProductVendorMapService productVendorMapService;
    private final NotificationService notificationService;

    private final OrderService orderService;

    private static void validateUserAccess(UserModel loggedInUser, String logMessageIfInvalid) throws DataException {

        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("null user not allowed", loggedInUser);

        if (!Arrays.asList(RoleEnum.VENDOR, RoleEnum.ADMIN).contains(loggedInUser.getRoleModel().getRoleName())){
            log.warn(logMessageIfInvalid);
            throw new DataException(GeneralConstants.ERROR, GeneralConstants.ACCESS_DENIED, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    @Transactional
    public String uploadProduct(UploadProductRequest uploadProductRequest, UserModel loggedInUser) throws DataException {

        uploadProductRequest.validate(GeneralConstants.INVALID_INPUT, "uploadProductRequest  : Invalid input");

        validateUserAccess(loggedInUser, "upload product has been attempted by a non-vendor user");

        //save a  new product model if it's a new product entirely or update the existing product's stock count
        ProductModel productModel = productService.saveNewProductModelOrUpdateProductStockCount(uploadProductRequest);

        ProductVendorMapModel productVendorMapModel = productVendorMapService.saveNewProductVendorMappingWithoutImages(productModel, uploadProductRequest, loggedInUser);

        UploadImagesResponse uploadImagesResponse = imageService.uploadImages(uploadProductRequest.getImages(), productVendorMapModel.getId(), productModel.getId());

        productVendorMapModel.setProductImagesPath(uploadImagesResponse.getUploadedImagesFolderPath());

        productVendorMapService.save(productVendorMapModel);

        Map<String, String> datasToSend = Map.of(GeneralConstants.NOTIFICATION_TYPE, GeneralConstants.NEW_PRODUCT_ALERT, "productVendorMapId", String.valueOf(productVendorMapModel.getId()));

        notificationService.notifyAllUsersByRole(RoleEnum.AFFILIATE, "New Product Available!", "Check out this "+productModel.getProductName()+" that arrived !", datasToSend);

        notificationService.notifyAllUsersByRole(RoleEnum.ADMIN, "New Product Uploaded", "Vendor : " + productVendorMapModel.getVendor().getUserName()+" added a new product : "+productModel.getProductName(), datasToSend);

        return "Successfully Uploaded Your Product";
    }

    @Override
    @Transactional
    public String editVendorSpecificProductDesc(Long productVendorMapId, String productDescription, UserModel loggedInUser) throws DataException {

        validateUserAccess(loggedInUser, "edit product has been attempted by a non-vendor user");
        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("Invalid input", productVendorMapId, productDescription);

        ProductVendorMapModel productVendorMapModel = productVendorMapService.getByProductVendorMapModelIdOrThrowException(productVendorMapId, "Product not found");
        productVendorMapService.validateOwnerShipOrThrowException(loggedInUser, productVendorMapModel, "Only the product owner can edit product details");

        productVendorMapModel.setVendorSpecificProductDesc(productDescription);
        productVendorMapService.save(productVendorMapModel);

        return "Description has been successfully updated";
    }

    @Override
    @Transactional
    public String deleteProductVendorMapping(Long productVendorMapId, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "delete product has been attempted by a non-vendor user");

        NullEmptyUtils.throwExceptionIfNullOrEmpty(productVendorMapId, "Invalid input");

        ProductVendorMapModel productVendorMapModel = productVendorMapService.getByProductVendorMapModelIdOrThrowException(productVendorMapId, GeneralConstants.PRODUCT_NOT_FOUND);

        productVendorMapService.validateOwnerShipOrThrowException(loggedInUser, productVendorMapModel, "only the product owner can delete this product");

        productVendorMapModel.setDeleteFlag(true);

        productService.decrementTotalStockCountByAndSave(productVendorMapModel.getProduct(), productVendorMapModel.getStockCount());

        productVendorMapService.save(productVendorMapModel);

        return "Deleted your product successfully";
    }

    @Override
    public String adjustVendorStock(StockAdjustmentRequest stockAdjustmentRequest, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "stock count update has been attempted by a non-vendor user");

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.INVALID_INPUT, stockAdjustmentRequest.productVendorMapId(), stockAdjustmentRequest.quantity(), stockAdjustmentRequest.operation());

        return stockAdjustmentRequest.operation().equals(StockOperation.ADD)
                ?
                addVendorStock(stockAdjustmentRequest.productVendorMapId(), loggedInUser, stockAdjustmentRequest.quantity())
                :
                subtractVendorStock(stockAdjustmentRequest.productVendorMapId(), loggedInUser, stockAdjustmentRequest.quantity());
    }

    @Transactional
    private String addVendorStock(Long productVendorMapId, UserModel loggedInUser, Long addCount) throws DataException {

        ProductVendorMapModel productVendorMapModel = productVendorMapService.getProductVendorMapModelIfOwnerOrAdminElseThrowException(productVendorMapId, loggedInUser, GeneralConstants.PRODUCT_NOT_FOUND);

        productVendorMapService.addVendorStockAndSave(productVendorMapModel, addCount);

        productService.incrementTotalStockByAndSave(productVendorMapModel.getProduct(), addCount);

        return "Stock updated successfully.";
    }

    @Transactional
    private String subtractVendorStock(Long productVendorMapId, UserModel loggedInUser, Long subtractCount) throws DataException {

        ProductVendorMapModel productVendorMapModel = productVendorMapService.getProductVendorMapModelIfOwnerOrAdminElseThrowException(productVendorMapId, loggedInUser, GeneralConstants.PRODUCT_NOT_FOUND);

        productVendorMapService.subtractVendorStockAndSave(productVendorMapModel, subtractCount);

        productService.decrementTotalStockCountByAndSave(productVendorMapModel.getProduct(), subtractCount);

        return "Stock updated successfully.";
    }

    @Override
    @Transactional
    public ProductCategoryDetails createCategory(String category, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser,  "product category creation has been attempted by a non-vendor user");
        ProductCategoryModel productCategoryModel = productService.saveProductCategory(category);
        return productService.mapProductCategoryModelToProductCategoryDetails(productCategoryModel);
    }

    @Override
    public CustomPageResponse<ProductDetails> getVendorProducts(Integer pageNumber, Integer pageSize, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "fetch vendor products has been attempted by a non-vendor user");
        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(GeneralConstants.PAGE_NUMBER_OR_SIZE_INVALID, pageNumber, pageSize);
        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);
        return productVendorMapService.getAllProductsByVendorId(loggedInUser.getId(), pageNumber, pageSize, GeneralConstants.INCLUDE_PROPERTY_ID_FALSE);
    }

    @Override
    public ProductDetails getProductDetails(UserModel loggedInUser, Long productVendorMapId) throws DataException {
        validateUserAccess(loggedInUser, "get Product Details By Id (API only for vendors and admins) has been attempted by a non-vendor user");
        ProductVendorMapModel productVendorMapModel =  productVendorMapService.getProductVendorMapModelIfOwnerOrAdminElseThrowException(productVendorMapId, loggedInUser, GeneralConstants.PRODUCT_NOT_FOUND);
        return productVendorMapService.mapProductVendorMapModelToProductDetails(productVendorMapModel, GeneralConstants.INCLUDE_PROPERTY_ID_FALSE);
    }

    @Override
    public ProductCategoryResponse getCategories(UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "get product categories has been attempted by a non-vendor user");
        return productService.getProductCategoryResponse();
    }

    @Override
    public CustomPageResponse<OrderDetails> getOrders(UserModel loggedInUser, Integer pageNumber, Integer pageSize, OrderEnum orderStatus) throws DataException {
        validateUserAccess(loggedInUser, "get orders received has been attempted by a non-vendor user");
        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("Invalid page number or page size", pageNumber, pageSize);
        pageNumber = PageUtil.adjustPageNumberInputFromFrontEndForZeroBasedIndexing(pageNumber);
        return orderService.getOrdersToAVendor(loggedInUser, pageNumber, pageSize, orderStatus);
    }

    @Override
    public OrderDetails markOrderAsShipped(Long orderId, UserModel loggedInUser) throws DataException {
        validateUserAccess(loggedInUser, "mark order as shipped has been attempted by a non-vendor user");
        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("invalid order id", orderId);
        return orderService.markOrderAsShipped(orderId, loggedInUser);
    }


}