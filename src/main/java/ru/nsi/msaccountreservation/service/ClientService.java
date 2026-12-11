package ru.nsi.msaccountreservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsi.msaccountreservation.entity.ClientEntity;
import ru.nsi.msaccountreservation.repository.ClientRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;

    public List<ClientEntity> findAll() {
        return clientRepository.findAll();
    }

    public Optional<ClientEntity> findById(UUID id) {
        return clientRepository.findById(id);
    }

    @Transactional
    public ClientEntity save(ClientEntity client) {
        return clientRepository.save(client);
    }

    @Transactional
    public void deleteById(UUID id) {
        clientRepository.deleteById(id);
    }

    @Transactional
    public void deleteAll(){
        clientRepository.deleteAll();
    }
}
