package ru.nsi.msaccountreservation.dto;

import lombok.Data;

@Data
public class ClientUpdateRequest {
    private String firstName;
    private String lastName;
    private String middleName;
}
