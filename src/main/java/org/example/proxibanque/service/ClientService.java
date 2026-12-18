package org.example.proxibanque.service;

import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.CompteCourant;
import org.example.proxibanque.model.CompteEpargne;
import org.example.proxibanque.model.Conseiller;
import org.example.proxibanque.repository.ClientRepository;
import org.example.proxibanque.repository.CompteRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ClientService {

    private ClientRepository clientRepository;
    private CompteRepository compteRepository;

    public ClientService(ClientRepository clientRepository, CompteRepository compteRepository) {
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
    }

    public Client creerClient(Conseiller conseiller, Client client) {
        client.setConseiller(conseiller);
        conseiller.ajouterClient(client);
        return clientRepository.save(client);
    }

    public Client lireClient(Integer id) {
        Client client = clientRepository.findById(id);
        if (client == null) {
            throw new IllegalArgumentException("Client introuvable : " + id);
        }
        return client;
    }

    public List<Client> lireTousLesClients() {
        return clientRepository.findAll();
    }

    public Client modifierClient(Integer id, Client clientAJour) {
        Client client = lireClient(id);
        client.setNom(clientAJour.getNom());
        client.setPrenom(clientAJour.getPrenom());
        client.setCodePostal(clientAJour.getCodePostal());
        client.setVille(clientAJour.getVille());
        client.setTelephone(clientAJour.getTelephone());
        return clientRepository.save(client);
    }

    // Supprime le client ET ses comptes
    public void supprimerClient(Integer id) {
        Client client = lireClient(id);

        if (client.getCompteCourant() != null) {
            compteRepository.deleteById(client.getCompteCourant().getId());
        }
        if (client.getCompteEpargne() != null) {
            compteRepository.deleteById(client.getCompteEpargne().getId());
        }
        client.getConseiller().retirerClient(client);
        clientRepository.deleteById(id);
    }

    public CompteCourant ouvrirCompteCourant(Integer idClient) {
        Client client = lireClient(idClient);
        if (client.getCompteCourant() != null) {
            throw new IllegalStateException("Le client a déjà un compte courant");
        }
        CompteCourant compte = new CompteCourant(null, idClient, 0.0, new Date());
        client.setCompteCourant(compte);
        compteRepository.save(compte);
        return compte;
    }

    public CompteEpargne ouvrirCompteEpargne(Integer idClient) {
        Client client = lireClient(idClient);
        if (client.getCompteEpargne() != null) {
            throw new IllegalStateException("Le client a déjà un compte épargne");
        }
        CompteEpargne compte = new CompteEpargne(null, idClient, 0.0, new Date());
        client.setCompteEpargne(compte);
        compteRepository.save(compte);
        return compte;
    }
}