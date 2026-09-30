package com.sistek.sos.analysis_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponseDto<T> {

    private List<T> items;
    private int currentPage;
    private int totalPages;
    private long totalItems;
    private int pageSize;

    // Spring Data Page nesnesini API'nin standart items ve sayfalama metadatasi yapisina cevirir.
    public static <S, T> PagedResponseDto<T> fromPage(
            Page<S> page,
            Function<S, T> mapper
    ) {
        List<T> items = page
                .getContent()
                .stream()
                .map(mapper)
                .toList();

        return new PagedResponseDto<>(
                items,
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements(),
                page.getSize()
        );
    }
}
