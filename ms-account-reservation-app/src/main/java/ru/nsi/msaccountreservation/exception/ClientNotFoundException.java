package ru.nsi.msaccountreservation.exception;

import java.util.UUID;

public class ClientNotFoundException extends RuntimeException {
    public ClientNotFoundException(UUID id) {
        super("Клиент с id " + id + " не найден ");
    }
}
