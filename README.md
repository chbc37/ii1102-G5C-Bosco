# Compagnie aérienne – Gestion des réservations

Application Java (Maven) de gestion d'une compagnie aérienne : personnes (pilotes, personnel cabine, passagers), vols, avions, aéroports et réservations.

## Prérequis
- JDK 17 ou plus
- Maven 3.8 ou plus

## Installation et exécution
```bash
mvn clean verify          # compile et lance les tests JUnit
mvn exec:java             # lance la démonstration (com.compagnie.Main)
```

## Structure
```
src/main/java/com/compagnie/
├── Main.java               démonstration
├── Statistiques.java       bonus : rapports (vols, passagers, revenus, destinations)
├── util/Registre.java      stockage en mémoire générique (CRUD)
└── model/
    ├── Personne.java       abstraite : identifiant, nom, adresse, contact, obtenirInfos()
    ├── Employe.java        abstraite : numeroEmploye, dateEmbauche, obtenirRole(), affecterVol(), obtenirVol()
    ├── Pilote.java         licence, heuresDeVol
    ├── PersonnelCabine.java qualification
    ├── Passager.java       passeport, reserverVol(), annulerReservation(), obtenirReservations()
    ├── Reservation.java    confirmerReservation(), annulerReservation(), modifierReservation()
    ├── Vol.java            planifierVol(), annulerVol(), modifierVol(), listingPassager(), obtenirVol(), planning()
    ├── Avion.java          affecterVol(), verifierDisponibilite()
    ├── Aeroport.java       affecterVol()
    ├── EtatVol.java / StatutReservation.java
```

Chaque classe concrète expose des méthodes CRUD statiques : `ajouter`, `chercher`, `modifier`, `supprimer`, `lister`.

## Règles métier
- Un avion ne peut pas être affecté à deux vols dont les créneaux se chevauchent (les vols annulés libèrent le créneau).
- Une réservation est confirmée seulement si un avion est affecté et qu'il reste des places sur chaque vol.
- Annuler un vol annule toutes les réservations qui le contiennent.
- Un équipage est complet s'il contient au moins un pilote et un membre du personnel cabine.

## Intégration continue
GitHub Actions (`.github/workflows/ci.yml`) lance `mvn verify` à chaque push et pull request sur `main`.

## Répartition du travail
| Membre | Contributions |
|--------|---------------|
| À compléter | |
| À compléter | |

**Note sur l'historique des commits**

Les 14 commits du 4 décembre 2026 (de `b321c87` à `6b0e2d6`) ont été réalisés depuis IntelliJ, connecté au compte GitHub `chbc37`. Ils portent toutefois l'adresse `cbosco063@gmail.com` (configuration Git locale), ce qui les rattache au compte `cbosco063-code`. Il s'agit d'une erreur de configuration locale et non d'un autre contributeur. L'adresse Git du dépôt local a été corrigée (`chbc63774@eleve.isep.fr`) : les commits réalisés après cette correction seront attribués au bon compte. Les commits existants n'ont pas été réécrits.
