package ru.nsi.msaccountreservation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.nsi.msaccountreservation.entity.ClientEntity;
import ru.nsi.msaccountreservation.entity.ClientStatus;
import ru.nsi.msaccountreservation.exception.ClientAlreadyExistsException;
import ru.nsi.msaccountreservation.exception.ClientNotFoundException;
import ru.nsi.msaccountreservation.model.*;
import ru.nsi.msaccountreservation.repository.ClientRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    /**
     * Создание клиента: если mdmId уже существует — сервис должен бросить ClientAlreadyExistsException.
     */
    @Test
    void create_shouldThrowException_whenMdmIdAlreadyExists() {
        when(clientRepository.existsByMdmId(1234567890L)).thenReturn(true);

        ClientCreateRequest request = new ClientCreateRequest();
        request.setMdmId(1234567890L);
        request.setFirstName("Иван");
        request.setLastName("Петров");

        assertThrows(ClientAlreadyExistsException.class, () -> {
            clientService.create(request);
        });
    }

    /**
     * Создание клиента: если mdmId новый — сервис сохраняет клиента и возвращает ClientResponse
     * с заполненными полями и статусом ACTIVE.
     */
    @Test
    void create_shouldReturnClientResponse_whenMdmIdIsNew() {
        when(clientRepository.existsByMdmId(1234567890L)).thenReturn(false);

        when(clientRepository.save(any(ClientEntity.class))).thenAnswer(invocation -> {
            ClientEntity entity = invocation.getArgument(0);
            entity.setId(randomUUID());
            return entity;
        });

        ClientCreateRequest request = new ClientCreateRequest();
        request.setMdmId(1234567890L);
        request.setFirstName("Иван");
        request.setLastName("Петров");

        ClientResponse response = clientService.create(request);

        assertNotNull(response);
        assertEquals(1234567890L, response.getMdmId());
        assertEquals("Иван", response.getFirstName());
        assertEquals(ru.nsi.msaccountreservation.model.ClientStatus.ACTIVE, response.getStatus());
    }

    /**
     * Получение клиента по ID: если клиент не найден — сервис должен бросить ClientNotFoundException.
     */
    @Test
    void getById_shouldThrowException_whenClientNotFound() {
        UUID id = randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.getById(id));

    }

    /**
     * Получение клиента по ID: если клиент найден — возвращается ClientResponseWithAccounts
     * с полями клиента и hasAccounts = false.
     */
    @Test
    void getById_shouldReturnClient_whenFound() {
        UUID id = UUID.randomUUID();
        ClientEntity entity = new ClientEntity();
        entity.setId(id);
        entity.setMdmId(1234567890L);
        entity.setFirstName("Иван");
        entity.setLastName("Петров");
        entity.setStatus(ClientStatus.ACTIVE);

        when(clientRepository.findById(id)).thenReturn(Optional.of(entity));

        ClientResponseWithAccounts response = clientService.getById(id);

        assertNotNull(response);
        assertEquals(id, response.getId());
        assertEquals("Иван", response.getFirstName());
        assertFalse(response.getHasAccounts());
    }

    /**
     * Поиск клиентов с пагинацией: возвращается страница с content и pageable,
     * заполненными на основе результата репозитория.
     */
    @Test
    void search_shouldReturnPageWithClients() {
        ClientEntity entity = new ClientEntity();
        entity.setId(UUID.randomUUID());
        entity.setMdmId(1234567890L);
        entity.setFirstName("Иван");
        entity.setLastName("Петров");
        entity.setStatus(ClientStatus.ACTIVE);

        Page<ClientEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);
        when(clientRepository.search(any(), any(), any(Pageable.class))).thenReturn(page);

        ClientPageResponse response = clientService.search(0, 20, "Петров", null);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Иван", response.getContent().get(0).getFirstName());
        assertEquals(1, response.getPageable().getTotalElements());
    }

    /**
     * Обновление клиента: если клиент не найден — сервис должен бросить ClientNotFoundException.
     */
    @Test
    void update_shouldThrowException_whenClientNotFound() {
        UUID id = UUID.randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        ClientUpdateRequest request = new ClientUpdateRequest();
        request.setFirstName("Светлана");

        assertThrows(ClientNotFoundException.class, () -> clientService.update(id, request));
    }

    /**
     * Обновление клиента: если клиент найден — поля обновляются и возвращается
     * ClientResponse с новыми значениями.
     */
    @Test
    void update_shouldUpdateFields_whenClientFound() {
        UUID id = UUID.randomUUID();
        ClientEntity entity = new ClientEntity();
        entity.setId(id);
        entity.setMdmId(1234567890L);
        entity.setFirstName("Иван");
        entity.setLastName("Петров");
        entity.setStatus(ClientStatus.ACTIVE);

        when(clientRepository.findById(id)).thenReturn(Optional.of(entity));
        when(clientRepository.save(any(ClientEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ClientUpdateRequest request = new ClientUpdateRequest();
        request.setFirstName("Светлана");
        request.setLastName("Петрова");

        ClientResponse response = clientService.update(id, request);

        assertEquals("Светлана", response.getFirstName());
        assertEquals("Петрова", response.getLastName());
    }

    /**
     * Soft delete: если клиент не найден — сервис должен бросить ClientNotFoundException.
     */
    @Test
    void delete_shouldThrowException_whenClientNotFound() {
        UUID id = UUID.randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.delete(id));
    }

    /**
     * Soft delete: если клиент найден — статус меняется на DELETED и сущность сохраняется.
     */
    @Test
    void delete_shouldSetStatusDeleted() {
        UUID id = UUID.randomUUID();
        ClientEntity entity = new ClientEntity();
        entity.setId(id);
        entity.setStatus(ClientStatus.ACTIVE);

        when(clientRepository.findById(id)).thenReturn(Optional.of(entity));
        when(clientRepository.save(any(ClientEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        clientService.delete(id);

        assertEquals(ClientStatus.DELETED, entity.getStatus());
        verify(clientRepository).save(entity);
    }

    /**
     * Проверка существования: если клиент не найден — сервис должен бросить ClientNotFoundException.
     */
    @Test
    void exists_shouldThrowException_whenClientNotFound() {
        UUID id = UUID.randomUUID();
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.exists(id));
    }
}
