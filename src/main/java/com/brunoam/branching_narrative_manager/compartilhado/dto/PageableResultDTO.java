package com.brunoam.branching_narrative_manager.compartilhado.dto;

public record PageableResultDTO<T>(
        T data,
        Long elementCount,
        Integer currentPage,
        Integer pageSize,
        Integer pageCount
) {

    public PageableResultDTO {
        var currentPageArg = currentPage;
        var pageSizeArg = pageSize;

        currentPage = 1;
        pageCount = 1;
        pageSize = elementCount.intValue();

        if (pageSizeArg != null) {
            currentPage = currentPageArg;
            pageSize = pageSizeArg;
            pageCount = (int) Math.ceil((double) elementCount / pageSize);
        }
    }

    public PageableResultDTO(T t, Long elementCount, Integer currentPage, Integer pageSize) {
        this(t, elementCount, currentPage, pageSize, 0);
    }
}
