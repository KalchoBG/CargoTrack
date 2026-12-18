package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.exception.ResourceNotFoundException;
import com.cargotrack.model.Client;
import com.cargotrack.model.enums.ClientType;
import com.cargotrack.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    public List<Client> findAll() {
        return clientRepository.findByDeletedFalse();
    }

    public Client findById(Long id) {
        return clientRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент", id));
    }

    public List<Client> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return clientRepository
                .findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndEikContainingIgnoreCase(query, query);
    }

    @Transactional
    public Client create(Client client) {
        if (clientRepository.existsByEikAndDeletedFalse(client.getEik())) {
            throw new BusinessRuleException("Клиент с ЕИК " + client.getEik() + " вече съществува");
        }
        client.setId(null);
        client.setDeleted(false);
        return clientRepository.save(client);
    }

    @Transactional
    public Client update(Long id, Client updated) {
        Client existing = findById(id);
        if (!existing.getEik().equals(updated.getEik())
                && clientRepository.existsByEikAndDeletedFalse(updated.getEik())) {
            throw new BusinessRuleException("Клиент с ЕИК " + updated.getEik() + " вече съществува");
        }
        existing.setName(updated.getName());
        existing.setEik(updated.getEik());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setType(updated.getType());
        existing.setLoyalCustomer(updated.isLoyalCustomer());
        return clientRepository.save(existing);
    }

    /** Логическо изтриване. */
    @Transactional
    public void delete(Long id) {
        Client client = findById(id);
        client.setDeleted(true);
        clientRepository.save(client);
    }
}
