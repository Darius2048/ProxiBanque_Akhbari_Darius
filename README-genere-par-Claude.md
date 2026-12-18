# ProxiBanque

API REST de gestion bancaire pour le réseau ProxiBanque, développée avec **Spring Boot** et une **architecture en couches**.

Fonctionnalités :

- création de clients, rattachés à un conseiller ;
- liste des clients rattachés à un conseiller ;
- virements de compte à compte (courant ↔ épargne, dans tous les sens) ;
- ouverture d'un compte courant ou d'un compte épargne pour un client ;
- audit des comptes (service `AuditService` : aucun compte débiteur de plus de 5000 €).

## Modèle

Le diagramme ci-dessous représente le modèle du domaine. Les agences ont été abandonnées, et les conseillers ne sont donc pas rattachés à une agence.

```mermaid
classDiagram
    class Conseiller {
        id
        nom
        prenom
    }
    class Client {
        id
        nom
        prenom
        codePostal
        ville
        telephone
    }
    class CompteCourant {
        id
        idClient
        solde
        dateOuverture
        decouvertAutorise = 1000
    }
    class CompteEpargne {
        id
        idClient
        solde
        dateOuverture
    }

    Conseiller "1" o-- "N" Client : gère
    Client "1" *-- "0..1" CompteCourant : possède
    Client "1" *-- "0..1" CompteEpargne : possède
```

- **Agrégation** (losange vide) entre `Conseiller` et `Client` : un client existe indépendamment de son conseiller.
- **Composition** (losange plein) entre `Client` et ses comptes : la suppression d'un client supprime ses comptes.

Schéma d'origine (manuscrit, avec l'agence barrée) :

![Diagramme UML manuscrit](docs/diagramme-uml.jpg)

## Architecture

```
org.example.proxibanque
├── ProxiBanqueApplication.java      point d'entrée + données de démonstration
├── model/                           Conseiller, Client, CompteCourant, CompteEpargne
├── repository/                      stockage en mémoire (HashMap) : Client, Compte, Conseiller
├── service/                         logique métier : ClientService, ConseillerService,
│                                    VirementService, AuditService
└── controller/                      endpoints REST : ClientController, ConseillerController,
                                     VirementController, ControllerExceptionHandler
```

Chaque couche ne parle qu'à la couche du dessous : `controller` → `service` → `repository` → `model`. Les services reçoivent leurs dépendances par le constructeur (injection par Spring).

## Lancer le projet

Prérequis : Java 17 ou plus.

```
./mvnw spring-boot:run
```

L'API écoute sur `http://localhost:8080`.

Les données sont **en mémoire** et sont remises à zéro à chaque redémarrage. Au lancement, `ProxiBanqueApplication` crée :

| Élément | Contenu |
|---|---|
| Conseiller 1 | Marie Dupont |
| Conseiller 2 | Julien Leroy |
| Client 1 | Paul Martin (conseiller 1), compte courant n° 1 à 2000 €, compte épargne n° 2 à 5000 € |
| Client 2 | Sophie Durand (conseiller 1), compte courant n° 3 à 300 € |

## Endpoints

| Méthode | URL | Description | Réponse |
|---|---|---|---|
| GET | `/conseillers/{id}/clients` | Clients rattachés à un conseiller | 200 |
| POST | `/clients?conseillerId={id}` | Crée un client (JSON dans le corps) rattaché à ce conseiller | 201 |
| POST | `/clients/{id}/compte-courant` | Ouvre un compte courant pour le client | 201 |
| POST | `/clients/{id}/compte-epargne` | Ouvre un compte épargne pour le client | 201 |
| POST | `/virements?compteDebit=1&compteCredit=3&montant=500` | Virement de compte à compte | 204 |

Seul le `GET` se teste dans un navigateur : les autres routes sont en `POST` (utiliser `curl`, Postman ou le client HTTP d'IntelliJ).

### Exemples

```
# Clients du conseiller 1
curl localhost:8080/conseillers/1/clients

# Créer un client rattaché au conseiller 2
curl -i -X POST "localhost:8080/clients?conseillerId=2" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Petit","prenom":"Lea","codePostal":13001,"ville":"Marseille","telephone":"0600000000"}'

# Ouvrir un compte courant au client 3
curl -i -X POST localhost:8080/clients/3/compte-courant

# Virer 500 € du compte 1 vers le compte 3
curl -i -X POST "localhost:8080/virements?compteDebit=1&compteCredit=3&montant=500"
```

### Codes d'erreur

| Code | Cas |
|---|---|
| 400 | Compte ou client introuvable, montant négatif ou nul, virement vers le même compte |
| 409 | Règle métier non respectée : découvert autorisé dépassé, solde d'épargne insuffisant, compte déjà ouvert |

## Règles métier

- Le **numéro de compte** est unique : un compte courant et un compte épargne ne peuvent pas avoir le même numéro.
- Un compte courant peut être à **découvert jusqu'à 1000 €**. Un compte épargne ne peut pas être débiteur.
- **Virement** : toutes les vérifications (montant, comptes distincts, existence, solde ou découvert) sont faites **avant** de modifier un solde. En cas d'erreur, aucun compte n'est modifié.
- La **suppression d'un client** supprime aussi ses comptes et le retire de la liste de son conseiller.
- Un client a au plus un compte courant et un compte épargne.

## Limites connues

- Stockage en mémoire uniquement (pas de base de données).
- L'audit (`AuditService`) n'est pas exposé par un endpoint.
- Le champ `adresse` du client et le taux de rémunération du compte épargne ne sont pas modélisés.
- Les montants sont des `double` (un système réel utiliserait `BigDecimal`).
- Pas de validation des champs d'un client à la création.
- La gestion des erreurs repose sur `IllegalArgumentException` et `IllegalStateException`, sans exceptions métier dédiées.
