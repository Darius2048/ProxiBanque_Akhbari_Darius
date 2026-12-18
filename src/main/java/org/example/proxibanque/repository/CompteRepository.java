package org.example.proxibanque.repository;

import org.example.proxibanque.model.Client;
import org.example.proxibanque.model.CompteCourant;
import org.example.proxibanque.model.CompteEpargne;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


// Remarque : le numéro d'un compte est absolument unique ; deux comptes courants ou épargne ne peuvent
// en aucun cas avoir le même numéro et même un compte courant et un compte épargne ne peuvent en aucun
// cas avoir le même numéro
@Repository
public class CompteRepository {

    // Le principe : j'utilise une HashMap qui contient les comptes à persister en base de données
    // On incrémente l'id à chaque création de compte
    private Map<Integer, Object> comptes = new HashMap<>();
    private Integer prochainId = 1;

    public CompteCourant save(CompteCourant compte) {
        if (compte.getId() == null) {
            compte.setId(prochainId);
            prochainId++;
        }
        comptes.put(compte.getId(), compte);
        return compte;
    }

    public CompteEpargne save(CompteEpargne compte) {
        if (compte.getId() == null) {
            compte.setId(prochainId);
            prochainId++;
        }
        comptes.put(compte.getId(), compte);
        return compte;
    }

    // Renvoie null si le compte n'existe pas
    public Object findById(Integer id) {
        return comptes.get(id);
    }

    public List<Object> findAll() {
        return new ArrayList<>(comptes.values());
    }

    public void deleteById(Integer id) {
        comptes.remove(id);
    }
}