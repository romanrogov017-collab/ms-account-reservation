package ru.nsi.msaccountreservation.exception;

public class ClientAlreadyExistsException extends RuntimeException {
    public ClientAlreadyExistsException(Long mdmId) {
        super("Клиент с mdmId: "+ mdmId + " уже существует ");
    }
}
