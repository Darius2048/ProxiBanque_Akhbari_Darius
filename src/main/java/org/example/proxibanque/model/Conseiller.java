package org.example.proxibanque.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Conseiller {
    @Getter
    @Setter
    private Integer id;
    @Getter
    @Setter
    private String nom;
    @Getter
    @Setter
    private String prenom;
    @Getter
    private final List<Client> clients = new ArrayList<>();

    public Conseiller(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    // Les deux côtés du lien Conseiller <-> Client doivent rester cohérents :
    // c'est ClientService qui appelle ces méthodes ET client.setConseiller(...).
    public void ajouterClient(Client client) {
        if (!clients.contains(client)) {
            clients.add(client);
        }
    }

    public void retirerClient(Client client) {
        clients.remove(client);
    }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}