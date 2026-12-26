package ru.nsi.msaccountreservation.dto;

import lombok.Data;

@Data
public class PageableInfo {
    private Integer pageNumber;
    private Integer pageSize;
    private Integer totalPages;
    private Integer totalElements;
}
