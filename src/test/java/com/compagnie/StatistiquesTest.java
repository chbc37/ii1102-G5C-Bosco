package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatistiquesTest extends BaseTest {

    @Test
    void statistiques() {
        Aeroport tun = Aeroport.ajouter(new Aeroport("TUN", "Tunis", ""));
        Avion gros = Avion.ajouter(new Avion("F-GROS", "A350", 300));
        Vol versNice = vol("V1", 8, 9);
        Vol versTunis = new Vol("V2", cdg, tun, JOUR.atTime(12, 0), JOUR.atTime(14, 0), 250).planifierVol();
        Vol annule = vol("V3", 15, 16);
        avion.affecterVol(versNice);
        gros.affecterVol(versTunis);
        annule.annulerVol();

        Passager p2 = Passager.ajouter(new Passager("PA2", "B", "", "", ""));
        Passager p3 = Passager.ajouter(new Passager("PA3", "C", "", "", ""));
        passager.reserverVol(versTunis).confirmerReservation();
        p2.reserverVol(versTunis).confirmerReservation();
        p3.reserverVol(versNice).confirmerReservation();
        p3.reserverVol(versNice); // en attente : non comptée

        assertEquals(2, Statistiques.nombreVols());
        assertEquals(3, Statistiques.passagersTransportes());
        assertEquals(600, Statistiques.revenusGeneres());
        assertEquals(List.of("Tunis", "Nice"), List.copyOf(Statistiques.destinationsPopulaires(5).keySet()));
        assertTrue(Statistiques.genererRapport().contains("Tunis"));
    }
}
