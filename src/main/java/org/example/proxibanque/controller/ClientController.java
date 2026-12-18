package org.example.proxibanque.controller;

import lombok.RequiredArgsConstructor;
import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.CompteCourant;
import org.example.proxibanque.model.CompteEpargne;
import org.example.proxibanque.model.Conseiller;
import org.example.proxibanque.service.ClientService;
import org.example.proxibanque.service.ConseillerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final ConseillerService conseillerService;

    // POST /clients?conseillerId=1 : crée un client rattaché à ce conseiller.
    @PostMapping
    ResponseEntity<Client> creerClient(@RequestParam Integer conseillerId, @RequestBody Client client) throws Exception{
        client.setId(null);
        client.setCompteCourant(null);
        client.setCompteEpargne(null);

        Conseiller conseiller = conseillerService.lireConseiller(conseillerId);
        Client cree = clientService.creerClient(conseiller, client);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    // Sans compte, un client ne peut pas faire de virement : on a donc besoin d'ouvrir des comptes.
    @PostMapping("/{id}/compte-courant")
    ResponseEntity<CompteCourant> ouvrirCompteCourant(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.ouvrirCompteCourant(id));
    }

    @PostMapping("/{id}/compte-epargne")
    ResponseEntity<CompteEpargne> ouvrirCompteEpargne(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.ouvrirCompteEpargne(id));
    }
}