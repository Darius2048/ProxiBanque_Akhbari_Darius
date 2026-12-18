package org.example.proxibanque.service;

import org.example.proxibanque.model.CompteCourant;
import org.example.proxibanque.model.CompteEpargne;
import org.example.proxibanque.repository.CompteRepository;
import org.springframework.stereotype.Service;

@Service
public class VirementService {

    private CompteRepository compteRepository;

    public VirementService(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    // On vérifie tout AVANT de modifier un solde : en cas d'erreur, aucun compte n'a été touché.
    public void virer(Integer numeroDebit, Integer numeroCredit, double montant) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
        if (numeroDebit.equals(numeroCredit)) {
            throw new IllegalArgumentException("Les deux comptes sont identiques");
        }
        verifierExistence(numeroDebit);
        verifierExistence(numeroCredit);

        debiter(numeroDebit, montant);
        crediter(numeroCredit, montant);
    }

    // Pas de classe commune : on essaie d'abord le courant, puis l'épargne.

    private void verifierExistence(Integer numero) {
        if (compteRepository.findById(numero) == null
                && compteRepository.findById(numero) == null) {
            throw new IllegalArgumentException("Compte introuvable : " + numero);
        }
    }

    private void debiter(Integer numero, double montant) {
        CompteCourant courant = (CompteCourant) compteRepository.findById(numero);
        if (courant != null) {
            if (courant.getSolde() - montant < -courant.getDecouvertAutorise()) {
                throw new IllegalStateException("Découvert autorisé dépassé : " + numero);
            }
            courant.setSolde(courant.getSolde() - montant);
        } else {
            CompteEpargne epargne = (CompteEpargne) compteRepository.findById(numero);
            if (epargne.getSolde() < montant) {
                throw new IllegalStateException("Solde insuffisant : " + numero);
            }
            epargne.setSolde(epargne.getSolde() - montant);
        }
    }

    private void crediter(Integer numero, double montant) {
        CompteCourant courant = (CompteCourant) compteRepository.findById(numero);
        if (courant != null) {
            courant.setSolde(courant.getSolde() + montant);
        } else {
            CompteEpargne epargne = (CompteEpargne) compteRepository.findById(numero);
            epargne.setSolde(epargne.getSolde() + montant);
        }
    }
}