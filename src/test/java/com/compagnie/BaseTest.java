package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;

/** Réinitialise les registres et fournit des données de test communes. */
public abstract class BaseTest {

    protected static final LocalDate JOUR = LocalDate.of(2026, 12, 10);

    protected Aeroport cdg;
    protected Aeroport nce;
    protected Avion avion;
    protected Pilote pilote;
    protected PersonnelCabine hotesse;
    protected Passager passager;

    @BeforeEach
    void reinitialiser() {
        Reservation.vider();
        Vol.vider();
        Avion.vider();
        Aeroport.vider();
        Pilote.vider();
        PersonnelCabine.vider();
        Passager.vider();

        cdg = Aeroport.ajouter(new Aeroport("CDG", "Paris", "Charles de Gaulle"));
        nce = Aeroport.ajouter(new Aeroport("NCE", "Nice", "Côte d'Azur"));
        avion = Avion.ajouter(new Avion("F-TEST", "A320", 2));
        pilote = Pilote.ajouter(new Pilote("P1", "Alice", "Paris", "a@x.fr", "E1",
                LocalDate.of(2015, 1, 1), "ATPL", 5000));
        hotesse = PersonnelCabine.ajouter(new PersonnelCabine("C1", "Karim", "Paris", "k@x.fr", "E2",
                LocalDate.of(2020, 1, 1), "Chef de cabine"));
        passager = Passager.ajouter(new Passager("PA1", "Sara", "Lyon", "06", "FR1"));
    }

    protected Vol vol(String numero, int heureDepart, int heureArrivee) {
        return new Vol(numero, cdg, nce, JOUR.atTime(heureDepart, 0), JOUR.atTime(heureArrivee, 0), 100)
                .planifierVol();
    }
}
