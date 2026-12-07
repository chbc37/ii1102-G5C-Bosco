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
Projet réalisé seul.

| Membre | Contributions |
|--------|---------------|
| chbc37 | Toutes les classes du modèle. Méthodes `obtenirInfos()`, `obtenirRole()`, `reserverVol()`, `affecterVol()`, `planifierVol()` et `verifierDisponibilite()`. **[humain]** |
| Claude (IA) | Le reste du code : méthodes CRUD, `Registre`, `Statistiques`, `Main`, tests et CI, dans les parties autorisées à l'IA par les sujets. **[ia]** |

Les contributions de l'IA sont détaillées dans `JOURNAL_IA.md`.
