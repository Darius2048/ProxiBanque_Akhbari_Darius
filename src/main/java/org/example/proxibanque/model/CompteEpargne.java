package org.example.proxibanque.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@AllArgsConstructor
public class CompteEpargne {
    @Getter
    @Setter
    private Integer id;
    @Getter
    @Setter
    private Integer idClient;
    @Getter
    @Setter
    private double solde;
    @Getter
    @Setter
    private Date date_ouverture;
}