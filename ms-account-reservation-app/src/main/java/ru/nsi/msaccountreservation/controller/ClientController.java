package ru.nsi.msaccountreservation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.nsi.msaccountreservation.dto.*;
import ru.nsi.msaccountreservation.service.ClientService;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse createClient(@Valid @RequestBody ClientCreateRequest request) {
        return clientService.create(request);
    }

    @GetMapping("/{clientID}")
    public ClientResponseWithAccounts getClientById(@PathVariable UUID clientID) {
        return clientService.getById(clientID);
    }

    @GetMapping
    public ClientPageResponse searchClients(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) Long mdmId) {
        return clientService.search(page, size, lastName, mdmId);
    }

    @PutMapping("/{clientId}")
    public ClientResponse updateClient(
            @PathVariable UUID clientId,
            @Valid @RequestBody ClientUpdateRequest request) {
        return clientService.update(clientId, request);
    }

    @DeleteMapping("/{clientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(@PathVariable UUID clientId) {
        clientService.delete(clientId);
    }

    @GetMapping("/{clientId}/exists")
    public ClientExistsResponse checkClientExists(@PathVariable UUID clientId) {
        return clientService.exists(clientId);
    }

}
