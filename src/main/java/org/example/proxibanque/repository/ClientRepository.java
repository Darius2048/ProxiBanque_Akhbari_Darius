package org.example.proxibanque.repository;

import org.example.proxibanque.model.Client;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ClientRepository {

    // Le principe : j'utilise une HashMap qui contient les clients à persister en base de données
    // On incrémente l'id à chaque création de client
    private Map<Integer, Client> clients = new HashMap<>();
    private Integer prochainId = 1;

    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(prochainId);
            prochainId++;
        }
        clients.put(client.getId(), client);
        return client;
    }

    // Renvoie null si le client n'existe pas
    public Client findById(Integer id) {
        return clients.get(id);
    }

    public List<Client> findAll() {
        return new ArrayList<>(clients.values());
    }

    public void deleteById(Integer id) {
        clients.remove(id);
    }
}