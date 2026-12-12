package ru.ngueu.autosalon.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ngueu.autosalon.domain.Client;
import ru.ngueu.autosalon.dto.ClientDto;
import ru.ngueu.autosalon.dto.ClientRequest;
import ru.ngueu.autosalon.repository.ClientRepository;

/** Операции с клиентами. */
@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientDto> list(String query) {
        List<Client> clients = (query == null || query.isBlank())
                ? clientRepository.findAllByOrderByLastNameAscFirstNameAsc()
                : clientRepository.search(query.trim());
        return clients.stream().map(ClientDto::of).toList();
    }

    @Transactional
    public ClientDto create(ClientRequest request) {
        clientRepository.findByPhone(request.phone()).ifPresent(existing -> {
            throw new BusinessException("Клиент с телефоном " + request.phone() + " уже зарегистрирован");
        });

        Client client = new Client();
        client.setLastName(request.lastName().trim());
        client.setFirstName(request.firstName().trim());
        client.setMiddleName(blankToNull(request.middleName()));
        client.setPhone(request.phone());
        client.setEmail(blankToNull(request.email()));
        client.setPassportSeries(blankToNull(request.passportSeries()));
        client.setPassportNumber(blankToNull(request.passportNumber()));
        client.setBirthDate(request.birthDate());

        return ClientDto.of(clientRepository.save(client));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
