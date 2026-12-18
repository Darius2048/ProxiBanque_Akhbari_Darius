package org.example.proxibanque.repository;

import org.example.proxibanque.model.Conseiller;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class ConseillerRepository {

    // Même principe que ClientRepository : une HashMap en mémoire, id incrémenté à la création
    private Map<Integer, Conseiller> conseillers = new HashMap<>();
    private Integer prochainId = 1;

    public Conseiller save(Conseiller conseiller) {
        if (conseiller.getId() == null) {
            conseiller.setId(prochainId);
            prochainId++;
        }
        conseillers.put(conseiller.getId(), conseiller);
        return conseiller;
    }

    // Renvoie null si le conseiller n'existe pas
    public Conseiller findById(Integer id) {
        return conseillers.get(id);
    }
}
