package com.warehouse.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    
    private List<T> records;
    private Long total;
    private Long pages;
    private Long current;
    private Long size;
    
    public PageResult() {}
    
    public PageResult(List<T> records, Long total, Long current, Long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = (total + size - 1) / size;
    }
}
