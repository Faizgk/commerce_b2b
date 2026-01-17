package com.amber.gkamber.dto;

import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.utils.NullEmptyUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Slf4j
public class UploadProductRequest {
    Long productId;
    String productName;
    String productDescription;
    Long stockCountToAdd;
    Long categoryId;
    BigDecimal productPrice;
    @JsonIgnore
    List<MultipartFile> images;

    public void validate(String exceptionMessage, String logMessage) throws DataException {

        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(new ExceptionAndLogMessage(exceptionMessage, logMessage), productName, productDescription, stockCountToAdd, categoryId, productPrice);

        NullEmptyUtils.throwExceptionIfStringLengthExceeds(Map.of(productName, 15, productDescription, 250), "Product name and Product Description should be less than 15 chars and 250 chars respectively");

    }
}
