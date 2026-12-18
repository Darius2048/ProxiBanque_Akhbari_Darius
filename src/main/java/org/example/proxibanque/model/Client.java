package org.example.proxibanque.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
public class Client {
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
    @Setter
    private int codePostal;
    @Getter
    @Setter
    private String ville;
    @Getter
    @Setter
    private String telephone;
    @Getter
    @Setter
    @JsonIgnore
    private Conseiller conseiller;
    @Getter
    @Setter
    private CompteCourant compteCourant;
    @Getter
    @Setter
    private CompteEpargne compteEpargne;

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}