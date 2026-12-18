package org.example.proxibanque.service;

import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.Conseiller;
import org.example.proxibanque.repository.ConseillerRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConseillerService {

    private ConseillerRepository conseillerRepository;

    public ConseillerService(ConseillerRepository conseillerRepository) {
        this.conseillerRepository = conseillerRepository;
    }

    public Conseiller creerConseiller(Conseiller conseiller) {
        return conseillerRepository.save(conseiller);
    }

    public Conseiller lireConseiller(Integer id) throws Exception {
        Conseiller conseiller = conseillerRepository.findById(id);
        if (conseiller == null) {
            throw new Exception("Conseiller introuvable : " + id);
        }
        return conseiller;
    }

    public List<Client> lireClientsDuConseiller(Integer id) throws Exception {
        return new ArrayList<>(lireConseiller(id).getClients());
    }
}
