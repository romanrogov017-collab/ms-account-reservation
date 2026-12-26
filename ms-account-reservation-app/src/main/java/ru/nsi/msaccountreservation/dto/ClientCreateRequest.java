package ru.nsi.msaccountreservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClientCreateRequest {
    @NotNull
    private Long mdmId;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String middleName;
}
