package com.amber.gkamber.dto;

import com.amber.gkamber.utils.PageUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;


/**
 * A Data Transfer Object (DTO) for a paginated response.
 * This provides a stable, custom JSON structure for API clients.
 *
 * @param <T> The type of the content within the page.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomPageResponse <T>{

    private List<T> content;

    private int pageNumber;

    private int pageSize;

    private long totalElements;

    private int totalPages;

    private boolean isFirst;

    private boolean isLast;

    //M is the input to the mapperFunction (eg : orderModel) and N is the output from the mapperFunction (eg : OrderDetails DTO)
    public static <M,N> CustomPageResponse<N> fromPage(Page<M> page, Function<M, N> mapEachFunction){

        CustomPageResponse<N> customPageResponse = new CustomPageResponse<>();
        customPageResponse.content = page.getContent().stream().map(mapEachFunction).toList();
        customPageResponse.pageNumber = PageUtil.adjustPageNumberOutputToFrontEndFromZeroBasedIndexing(page.getNumber());
        customPageResponse.pageSize = page.getSize();
        customPageResponse.totalElements = page.getTotalElements();
        customPageResponse.totalPages = page.getTotalPages();
        customPageResponse.isFirst = page.isFirst();
        customPageResponse.isLast = page.isLast();
        return  customPageResponse;
    }

}
