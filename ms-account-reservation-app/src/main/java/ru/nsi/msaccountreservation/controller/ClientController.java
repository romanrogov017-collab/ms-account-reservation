package ru.nsi.msaccountreservation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsi.msaccountreservation.api.ClientsApi;
import ru.nsi.msaccountreservation.model.*;
import ru.nsi.msaccountreservation.service.ClientService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ClientController implements ClientsApi {

    private final ClientService clientService;

    @Override
    public ResponseEntity<ClientExistsResponse> checkClientExists(UUID clientId) {
        return ResponseEntity.ok(clientService.exists(clientId));
    }

    @Override
    public ResponseEntity<ClientResponse> createClient(ClientCreateRequest clientCreateRequest) {
        ClientResponse response = clientService.create(clientCreateRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<Void> deleteClient(UUID clientId) {
        clientService.delete(clientId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ClientResponseWithAccounts> getClientById(UUID clientId) {
        return ResponseEntity.ok(clientService.getById(clientId));
    }

    @Override
    public ResponseEntity<ClientPageResponse> searchClients(Integer page, Integer size, String lastName, Long mdmId) {
        return ResponseEntity.ok(clientService.search(page, size, lastName, mdmId));
    }

    @Override
    public ResponseEntity<ClientResponse> updateClient(UUID clientId, ClientUpdateRequest clientUpdateRequest) {
        return ResponseEntity.ok(clientService.update(clientId, clientUpdateRequest));
    }
}