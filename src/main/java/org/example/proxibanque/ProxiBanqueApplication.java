package org.example.proxibanque;

import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.Conseiller;
import org.example.proxibanque.service.ClientService;
import org.example.proxibanque.service.ConseillerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProxiBanqueApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProxiBanqueApplication.class, args);
    }

    // Les données sont en mémoire : sans ceci, l'API démarrerait sans aucun conseiller
    // (donc impossible de créer un client)
    @Bean
    public CommandLineRunner initDonnees(ConseillerService conseillerService, ClientService clientService) {
        return args -> {
            Conseiller marie = conseillerService.creerConseiller(new Conseiller("Dupont", "Marie"));
            conseillerService.creerConseiller(new Conseiller("Leroy", "Julien"));

            Client paul = clientService.creerClient(marie,
                    new Client(null, "Martin", "Paul", 75011, "Paris", "0102030405", null, null, null));
            clientService.ouvrirCompteCourant(paul.getId()).setSolde(2000);
            clientService.ouvrirCompteEpargne(paul.getId()).setSolde(5000);

            Client sophie = clientService.creerClient(marie,
                    new Client(null, "Durand", "Sophie", 69003, "Lyon", "0607080910", null, null, null));
            clientService.ouvrirCompteCourant(sophie.getId()).setSolde(300);
        };
    }
}