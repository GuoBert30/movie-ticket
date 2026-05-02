package com.movie.vo;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private Long total;
    private Integer pages;
    private List<T> list;

    public static <T> PageResult<T> of(Long total, Integer pages, List<T> list) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setPages(pages);
        pageResult.setList(list);
        return pageResult;
    }
}
