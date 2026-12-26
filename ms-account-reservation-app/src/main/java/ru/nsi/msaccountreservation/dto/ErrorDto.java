package ru.nsi.msaccountreservation.dto;

import lombok.Data;

@Data
public class ErrorDto {
    private String errorCode;
    private String errorDescription;
    private Integer statusCode;
}
