package ru.nsi.msaccountreservation.dto;

import lombok.Data;
import ru.nsi.msaccountreservation.entity.ClientStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class ClientResponse {
    private UUID id;
    private Long mdmId;
    private String firstName;
    private String lastName;
    private String middleName;
    private ClientStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
