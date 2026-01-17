package com.amber.gkamber.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProductCategoryResponse {
    List<ProductCategoryDetails> categoryDetailsList;
    Integer totalCount;
}
