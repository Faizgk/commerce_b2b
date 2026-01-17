package com.amber.gkamber.dto;

import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class OrderRequest {
    private Long productVendorMapId;
    private Integer quantity;
    private String address;
    private String postalCode;
    private String phonePrimary;
    private String phoneSecondary;
    private String idemPotencyKey;

    public void validateInputs() throws DataException {
        NullEmptyUtils.throwExceptionIfAnyNullOrEmptyOrZeroOrNegative("productVendorMapId or quantity values are invalid", productVendorMapId, quantity);

        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("address and phone primary must be provided", address, phonePrimary);

        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty("order identifier key cannot be null", idemPotencyKey);

        Map<String, Integer> mapOfStringAndTheirMaxLengthValid = new HashMap<>(Map.of(address, 90, phonePrimary, 21));

        if(!NullEmptyUtils.isNull(phoneSecondary)) mapOfStringAndTheirMaxLengthValid.put(phoneSecondary, 21);
        if(!NullEmptyUtils.isNull(postalCode)) mapOfStringAndTheirMaxLengthValid.put(postalCode, 20);

        NullEmptyUtils.throwExceptionIfStringLengthExceeds(mapOfStringAndTheirMaxLengthValid, "input length too long for address/phone/postalCode");

    }
}
