package com.amber.gkamber.commons;


import com.amber.gkamber.exceptions.DataException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.*;

@Slf4j
public class GeneralConstants {

    public static final String EXCEPTION = "Exception";
    public static final String ERROR = "Error{},";
    public static final String SOMETHING_WENT_WRONG = "Something went wrong. Please Try again Later";
    public static final String ACCESS_DENIED = "ACCESS DENIED";

    public static final String NOTIFICATION_TYPE = "notificationType";

    public static final String PAGE_NUMBER_OR_SIZE_INVALID = "Page number and size must be a positive integer";

    public static final boolean INCLUDE_PROPERTY_ID_TRUE = true;
    public static final boolean INCLUDE_PROPERTY_ID_FALSE = false;

    public static final String CHARACTER_CONSTANT = " characters";
    public static final Integer MAX_MOBILE_NUMBER_LENGTH = 20;

    public static final Set<String> SUPPORTED_IMAGE_FORMATS = Set.of("JPEG", "JPG", "PNG");

    public static final Map<String, String> IMAGE_FORMATS_TO_CONTENT_TYPE = Map.of(
            "JPG", "image/jpeg",
            "JPEG", "image/jpeg",
            "PNG", "image/png"
    );
    public static final String PRODUCT_NOT_FOUND = "Product not found";
    public static final String INVALID_INPUT = "Invalid input, please check all the fields";
    public static final boolean INCLUDE_USER_ID_FALSE = false;
    public static final boolean INCLUDE_USER_ID_TRUE = true;


    public static final String NEW_ORDER_ALERT = "new order";
    public static final String NEW_PRODUCT_ALERT = "new product alert";
    public static final Long SHIPPING_PRICE = 25L;


    private GeneralConstants() throws DataException
    {
        log.error("Some one trying to instantiate GeneralConstants class");
        throw new DataException(GeneralConstants.EXCEPTION, "Not allowed to create an instance",
                HttpStatus.BAD_REQUEST);
    }
}
