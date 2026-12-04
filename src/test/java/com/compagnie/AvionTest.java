package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AvionTest extends BaseTest {

    @Test
    void affecterVolSiDisponible() {
        Vol v1 = vol("V1", 8, 10);
        avion.affecterVol(v1);
        assertSame(avion, v1.getAvion());
    }

    @Test
    void creneauxQuiSeChevauchentRefuses() {
        Vol v1 = vol("V1", 8, 10);
        Vol v2 = vol("V2", 9, 11);
        avion.affecterVol(v1);

        assertFalse(avion.verifierDisponibilite(JOUR.atTime(9, 0), JOUR.atTime(11, 0)));
        assertThrows(IllegalStateException.class, () -> avion.affecterVol(v2));
        assertNull(v2.getAvion());
    }

    @Test
    void creneauxConsecutifsAcceptes() {
        Vol v1 = vol("V1", 8, 10);
        Vol v2 = vol("V2", 10, 12);
        avion.affecterVol(v1);
        assertTrue(avion.verifierDisponibilite(JOUR.atTime(10, 0), JOUR.atTime(12, 0)));
        avion.affecterVol(v2);
        assertEquals(2, avion.getVols().size());
    }

    @Test
    void volAnnuleLibereLAvion() {
        Vol v1 = vol("V1", 8, 10);
        avion.affecterVol(v1);
        v1.annulerVol();
        assertTrue(avion.verifierDisponibilite(JOUR.atTime(8, 0), JOUR.atTime(10, 0)));
    }

    @Test
    void modifierVolVerifieLaDisponibiliteDeLAvion() {
        Vol v1 = vol("V1", 8, 10);
        Vol v2 = vol("V2", 12, 14);
        avion.affecterVol(v1);
        avion.affecterVol(v2);
        assertThrows(IllegalStateException.class, () -> v2.modifierVol(JOUR.atTime(9, 0), JOUR.atTime(11, 0)));
        // déplacer un vol sur son propre créneau élargi ne doit pas entrer en conflit avec lui-même
        v1.modifierVol(JOUR.atTime(7, 0), JOUR.atTime(11, 0));
    }

    @Test
    void avionsDisponibles() {
        Avion autre = Avion.ajouter(new Avion("F-AUTRE", "B737", 150));
        avion.affecterVol(vol("V1", 8, 10));
        var dispo = Avion.avionsDisponibles(JOUR.atTime(9, 0), JOUR.atTime(10, 0));
        assertEquals(1, dispo.size());
        assertSame(autre, dispo.get(0));
    }

    @Test
    void capaciteInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new Avion("X", "Y", 0));
    }
}
