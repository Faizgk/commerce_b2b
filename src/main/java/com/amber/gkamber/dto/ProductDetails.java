package com.amber.gkamber.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetails {
    @JsonInclude(JsonInclude.Include.NON_NULL) //only show productId if it is not null
    Long productId;
    Long productVendorMapId;
    String productName;
    String productDescription;
    String productCategory;
    Long stockCount;
    List<String> imageFileNames;
    String mainImageBase64;
}
