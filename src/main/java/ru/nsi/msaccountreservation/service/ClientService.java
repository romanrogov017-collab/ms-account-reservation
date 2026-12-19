package ru.nsi.msaccountreservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsi.msaccountreservation.entity.ClientEntity;
import ru.nsi.msaccountreservation.exception.ClientAlreadyExistsException;
import ru.nsi.msaccountreservation.exception.ClientNotFoundException;
import ru.nsi.msaccountreservation.model.*;
import ru.nsi.msaccountreservation.repository.ClientRepository;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public ClientResponse create(ClientCreateRequest request) {
        if (clientRepository.existsByMdmId(request.getMdmId())) {
            throw new ClientAlreadyExistsException(request.getMdmId());
        }
        ClientEntity client = new ClientEntity();
        client.setMdmId(request.getMdmId());
        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setMiddleName(request.getMiddleName());
        client.setStatus(ru.nsi.msaccountreservation.entity.ClientStatus.ACTIVE);

        ClientEntity saved = clientRepository.save(client);
        return toResponse(saved);
    }

    public ClientResponseWithAccounts getById(UUID id) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        ClientResponseWithAccounts response = new ClientResponseWithAccounts();
        fillResponseFields(response, client);
        response.setHasAccounts(false); // пока всегда false
        return response;
    }

    public ClientPageResponse search(Integer page, Integer size, String lastName, Long mdmId) {
        Pageable pageable = PageRequest.of(page != null ? page : 0,
                size != null ? size : 20);

        Page<ClientEntity> pageResult = clientRepository.search(lastName, mdmId, pageable);

        List<ClientShortResponse> content = pageResult.getContent().stream()
                .map(this::toShortResponse)
                .toList();

        PageableInfo pageableInfo = new PageableInfo();
        pageableInfo.setPageNumber(pageResult.getNumber());
        pageableInfo.setPageSize(pageResult.getSize());
        pageableInfo.setTotalPages(pageResult.getTotalPages());
        pageableInfo.setTotalElements((int) pageResult.getTotalElements());

        ClientPageResponse response = new ClientPageResponse();
        response.setContent(content);
        response.setPageable(pageableInfo);
        return response;
    }

    @Transactional
    public ClientResponse update(UUID id, ClientUpdateRequest request) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        if (request.getFirstName() != null) client.setFirstName(request.getFirstName());
        if (request.getLastName() != null) client.setLastName(request.getLastName());
        if (request.getMiddleName() != null) client.setMiddleName(request.getMiddleName());

        ClientEntity saved = clientRepository.save(client);
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        client.setStatus(ru.nsi.msaccountreservation.entity.ClientStatus.DELETED);
        clientRepository.save(client);
    }

    public ClientExistsResponse exists(UUID id) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        ClientExistsResponse response = new ClientExistsResponse();
        response.setExists(true);
        response.setClientId(client.getId());
        response.setStatus(ru.nsi.msaccountreservation.model.ClientStatus.fromValue(client.getStatus().name()));
        return response;
    }

    private ClientResponse toResponse(ClientEntity client) {
        ClientResponse response = new ClientResponse();
        fillResponseFields(response, client);
        return response;
    }

    private void fillResponseFields(ClientResponse response, ClientEntity client) {
        response.setId(client.getId());
        response.setMdmId(client.getMdmId());
        response.setFirstName(client.getFirstName());
        response.setLastName(client.getLastName());
        response.setMiddleName(client.getMiddleName());
        response.setStatus(ru.nsi.msaccountreservation.model.ClientStatus.fromValue(client.getStatus().name()));
        response.setCreatedAt(client.getCreatedAt() != null ? client.getCreatedAt().atOffset(ZoneOffset.UTC) : null);
        response.setUpdatedAt(client.getUpdatedAt() != null ? client.getUpdatedAt().atOffset(ZoneOffset.UTC) : null);
    }

    private void fillResponseFields(ClientResponseWithAccounts response, ClientEntity client) {
        response.setId(client.getId());
        response.setMdmId(client.getMdmId());
        response.setFirstName(client.getFirstName());
        response.setLastName(client.getLastName());
        response.setMiddleName(client.getMiddleName());
        response.setStatus(ru.nsi.msaccountreservation.model.ClientStatus.fromValue(client.getStatus().name()));
        response.setCreatedAt(client.getCreatedAt() != null ? client.getCreatedAt().atOffset(ZoneOffset.UTC) : null);
        response.setUpdatedAt(client.getUpdatedAt() != null ? client.getUpdatedAt().atOffset(ZoneOffset.UTC) : null);
        response.setHasAccounts(false);
    }

    private ClientShortResponse toShortResponse(ClientEntity client) {
        ClientShortResponse response = new ClientShortResponse();
        response.setId(client.getId());
        response.setMdmId(client.getMdmId());
        response.setFirstName(client.getFirstName());
        response.setLastName(client.getLastName());
        response.setMiddleName(client.getMiddleName());
        response.setStatus(ru.nsi.msaccountreservation.model.ClientStatus.fromValue(client.getStatus().name()));
        return response;
    }
}
