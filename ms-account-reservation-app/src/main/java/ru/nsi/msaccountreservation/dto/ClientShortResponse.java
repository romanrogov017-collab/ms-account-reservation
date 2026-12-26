package ru.nsi.msaccountreservation.dto;

import lombok.Data;
import ru.nsi.msaccountreservation.entity.ClientStatus;

import java.util.UUID;

@Data
public class ClientShortResponse {
    private UUID id;
    private Long mdmId;
    private String firstName;
    private String lastName;
    private String middleName;
    private ClientStatus status;
}
