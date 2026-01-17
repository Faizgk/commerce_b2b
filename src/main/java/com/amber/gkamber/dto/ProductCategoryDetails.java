package com.amber.gkamber.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductCategoryDetails {
    Long id;
    String categoryName;
}
