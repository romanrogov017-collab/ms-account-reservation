package ru.nsi.msaccountreservation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.nsi.msaccountreservation.model.ClientCreateRequest;
import ru.nsi.msaccountreservation.model.ClientUpdateRequest;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createClient_shouldReturn201_whenRequestIsValid() throws Exception {
        // Готовим JSON для отправки
        ClientCreateRequest request = new ClientCreateRequest();
        request.setMdmId(9999999999L);
        request.setFirstName("Тест");
        request.setLastName("Тестов");

        // Отправляем POST-запрос и проверяем ответ
        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Тест"));
    }

    @Test
    void createClient_shouldReturn400_whenFirstNameIsMissing() throws Exception {

        String invalidJson = """
                {
                  "mdmId": 9999999998,
                  "lastName": "Тестов"
                }
                """;

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    /**
     * Проверка существования клиента: если клиент создан — GET /clients/{id}/exists
     * возвращает 200 и тело с exists=true, clientId и статусом ACTIVE.
     */
    @Test
    void checkClientExists_shouldReturn200_whenClientExists() throws Exception {
        // 1. Создаём клиента через API (POST), чтобы получить его id
        ClientCreateRequest createRequest = new ClientCreateRequest();
        createRequest.setMdmId(System.currentTimeMillis()); // уникальный mdmId
        createRequest.setFirstName("Тест");
        createRequest.setLastName("Тестов");

        String responseJson = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2. Достаём id из ответа
        String clientId = objectMapper.readTree(responseJson).get("id").asText();

        // 3. Вызываем exists
        mockMvc.perform(get("/api/v1/clients/{clientId}/exists", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true))
                .andExpect(jsonPath("$.clientId").value(clientId))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    /**
     * Проверка существования клиента: если клиента нет — возвращается 404 Not Found.
     */
    @Test
    void checkClientExists_shouldReturn404_whenClientNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/clients/{clientId}/exists", randomId))
                .andExpect(status().isNotFound());
    }

    /**
     * Получение клиента по ID: если клиент создан — GET /clients/{id} возвращает 200,
     * поля клиента и hasAccounts = false.
     */
    @Test
    void getClientById_shouldReturn200_whenClientExists() throws Exception {
        // 1. Создаём клиента через API, чтобы получить его id
        ClientCreateRequest createRequest = new ClientCreateRequest();
        createRequest.setMdmId(System.currentTimeMillis());
        createRequest.setFirstName("Иван");
        createRequest.setLastName("Петров");
        createRequest.setMiddleName("Сергеевич");

        String responseJson = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String clientId = objectMapper.readTree(responseJson).get("id").asText();

        mockMvc.perform(get("/api/v1/clients/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(clientId))
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Петров"))
                .andExpect(jsonPath("$.middleName").value("Сергеевич"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.hasAccounts").value(false));
    }

    /**
     * Получение клиента по ID: если клиент не найден — возвращается 404 Not Found.
     */
    @Test
    void getClientById_shouldReturn404_whenClientNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/clients/{clientId}", randomId))
                .andExpect(status().isNotFound());
    }

    /**
     * Поиск клиентов: возвращается 200 и структура ClientPageResponse
     * (content + pageable) даже если клиентов нет.
     */
    @Test
    void searchClients_shouldReturn200_withPageStructure() throws Exception {
        mockMvc.perform(get("/api/v1/clients")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(20))
                .andExpect(jsonPath("$.pageable.totalPages").exists())
                .andExpect(jsonPath("$.pageable.totalElements").exists());
    }

    /**
     * Поиск клиентов: фильтр по lastName возвращает только подходящих клиентов.
     */
    @Test
    void searchClients_shouldFilterByLastName() throws Exception {
        // Создаём двух клиентов с разными фамилиями
        ClientCreateRequest first = new ClientCreateRequest();
        first.setMdmId(System.currentTimeMillis());
        first.setFirstName("Иван");
        first.setLastName("УникальныйФамилия");

        ClientCreateRequest second = new ClientCreateRequest();
        second.setMdmId(System.currentTimeMillis() + 1);
        second.setFirstName("Пётр");
        second.setLastName("ДругаяФамилия");

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(second)))
                .andExpect(status().isCreated());

        // Ищем по lastName
        mockMvc.perform(get("/api/v1/clients")
                        .param("lastName", "УникальныйФамилия"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].lastName").value("УникальныйФамилия"));
    }

    /**
     * Удаление клиента (soft delete): если клиент существует — возвращается 204 No Content,
     * а статус клиента в БД меняется на DELETED.
     */
    @Test
    void deleteClient_shouldReturn204_whenClientExists() throws Exception {
        // 1. Создаём клиента
        ClientCreateRequest createRequest = new ClientCreateRequest();
        createRequest.setMdmId(System.currentTimeMillis());
        createRequest.setFirstName("Иван");
        createRequest.setLastName("Петров");

        String responseJson = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String clientId = objectMapper.readTree(responseJson).get("id").asText();

        // 2. Удаляем
        mockMvc.perform(delete("/api/v1/clients/{clientId}", clientId))
                .andExpect(status().isNoContent());

        // 3. Проверяем, что статус стал DELETED
        mockMvc.perform(get("/api/v1/clients/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELETED"));
    }

    /**
     * Удаление клиента: если клиент не найден — возвращается 404 Not Found.
     */
    @Test
    void deleteClient_shouldReturn404_whenClientNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/clients/{clientId}", randomId))
                .andExpect(status().isNotFound());
    }

    /**
     * Обновление клиента: если клиент существует — возвращается 200 и обновлённые поля.
     */
    @Test
    void updateClient_shouldReturn200_whenClientExists() throws Exception {
        // 1. Создаём клиента
        ClientCreateRequest createRequest = new ClientCreateRequest();
        createRequest.setMdmId(System.currentTimeMillis());
        createRequest.setFirstName("Иван");
        createRequest.setLastName("Петров");

        String responseJson = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String clientId = objectMapper.readTree(responseJson).get("id").asText();

        // 2. Обновляем
        ClientUpdateRequest updateRequest = new ClientUpdateRequest();
        updateRequest.setFirstName("Светлана");
        updateRequest.setLastName("Петрова");
        updateRequest.setMiddleName("Сергеевна");

        mockMvc.perform(put("/api/v1/clients/{clientId}", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Светлана"))
                .andExpect(jsonPath("$.lastName").value("Петрова"))
                .andExpect(jsonPath("$.middleName").value("Сергеевна"));
    }

    /**
     * Обновление клиента: если клиент не найден — возвращается 404.
     */
    @Test
    void updateClient_shouldReturn404_whenClientNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();

        ClientUpdateRequest updateRequest = new ClientUpdateRequest();
        updateRequest.setFirstName("Светлана");

        mockMvc.perform(put("/api/v1/clients/{clientId}", randomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }
}
