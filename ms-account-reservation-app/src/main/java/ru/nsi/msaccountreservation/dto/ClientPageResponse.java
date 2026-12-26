package ru.nsi.msaccountreservation.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClientPageResponse {
    private List<ClientShortResponse> content;
    private PageableInfo pageable;
}
