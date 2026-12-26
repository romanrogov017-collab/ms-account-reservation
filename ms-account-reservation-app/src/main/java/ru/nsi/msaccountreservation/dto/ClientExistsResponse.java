package ru.nsi.msaccountreservation.dto;

import lombok.Data;
import ru.nsi.msaccountreservation.entity.ClientStatus;

import java.util.UUID;

@Data
public class ClientExistsResponse {
    private Boolean exists;
    private UUID clientId;
    private ClientStatus status;
}
