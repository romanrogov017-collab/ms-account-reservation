package ru.nsi.msaccountreservation.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ClientResponseWithAccounts extends ClientResponse {
    private Boolean hasAccounts;
}
