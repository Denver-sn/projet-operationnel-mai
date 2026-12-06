package com.example.demo.Service;

import com.example.demo.Entity.Client;
import com.example.demo.Entity.Order;
import com.example.demo.Repository.ClientRepository;
import com.example.demo.Repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public ClientService(ClientRepository clientRepository, OrderRepository orderRepository) {
        this.clientRepository = clientRepository;
        this.orderRepository = orderRepository;
    }

    public List<Client> getAll() {
        return clientRepository.findAll();
    }

    public Client getById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client " + id + " introuvable"));
    }

    public List<Order> getOrders(Long id) {
        getById(id);
        return orderRepository.findByClientId(id);
    }

    public Client add(Client client) {
        if (clientRepository.existsByEmail(client.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email est déjà utilisé");
        }
        client.setId(null);
        return clientRepository.save(client);
    }

    public Client update(Long id, Client client) {
        Client existing = getById(id);
        existing.setFirstname(client.getFirstname());
        existing.setLastname(client.getLastname());
        existing.setEmail(client.getEmail());
        return clientRepository.save(existing);
    }

    public void delete(Long id) {
        Client client = getById(id);
        if (orderRepository.existsByClientId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce client a des commandes, il ne peut pas être supprimé");
        }
        clientRepository.delete(client);
    }
}
