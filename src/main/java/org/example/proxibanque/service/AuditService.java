package org.example.proxibanque.service;

import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.CompteCourant;
import org.example.proxibanque.model.CompteEpargne;
import org.example.proxibanque.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuditService {

    private static final double SEUIL_DEBITEUR_COMPTES_COURANTS = -5000;

    private ClientRepository clientRepository;

    public AuditService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // Parcourt les comptes courants de chaque client et signale ceux qui sont
    // débiteurs de plus de SEUIL_DEBITEUR_COMPTES_COURANTS €.
    // Je pars du principe qu'un compte épargne ne doit jamais être débiteur.
    // Liste vide = audit sans anomalie.
    public List<String> auditer() {
        List<String> anomalies = new ArrayList<>();

        for (Client client : clientRepository.findAll()) {
            CompteCourant courant = client.getCompteCourant();
            if (courant != null && courant.getSolde() < SEUIL_DEBITEUR_COMPTES_COURANTS) {
                anomalies.add(descriptionAnomalie(client, courant.getId(), courant.getSolde()));
            }

            CompteEpargne epargne = client.getCompteEpargne();
            if (epargne != null && epargne.getSolde() < 0) {
                anomalies.add(descriptionAnomalie(client, epargne.getId(), epargne.getSolde()));
            }
        }
        return anomalies;
    }

    private String descriptionAnomalie(Client client, Integer numeroCompte, double solde) {
        return "Client " + client.getId() + " (" + client.getPrenom() + " " + client.getNom()
                + ") : compte " + numeroCompte + " débiteur de " + (-solde) + " €";
    }
}
