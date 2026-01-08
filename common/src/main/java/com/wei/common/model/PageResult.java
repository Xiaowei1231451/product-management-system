package com.wei.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<T> content;
    private Long totalElements;
    private Integer totalPages;
    private Integer size;
    private Integer number;
    
    public PageResult(List<T> content, Long totalElements, Integer size, Integer number) {
        this.content = content;
        this.totalElements = totalElements;
        this.size = size;
        this.number = number;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
    }
}