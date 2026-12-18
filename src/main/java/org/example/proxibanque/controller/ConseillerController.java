package org.example.proxibanque.controller;

import lombok.RequiredArgsConstructor;
import org.example.proxibanque.model.Client;
import org.example.proxibanque.service.ConseillerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/conseillers")
@RequiredArgsConstructor
public class ConseillerController {

    private final ConseillerService conseillerService;

    // GET /conseillers/{id}/clients : les clients rattachés à ce conseiller
    // (Client doit avoir @JsonIgnore sur son champ conseiller, sinon le JSON boucle à l'infini)
    @GetMapping("/{id}/clients")
    List<Client> clientsDuConseiller(@PathVariable Integer id) throws Exception {
        return conseillerService.lireClientsDuConseiller(id);
    }
}

