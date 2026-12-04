package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VolTest extends BaseTest {

    @Test
    void affecterEquipage() {
        Vol v = vol("V1", 8, 9);
        assertFalse(v.equipageComplet());
        pilote.affecterVol(v);
        hotesse.affecterVol(v);

        assertTrue(v.equipageComplet());
        assertEquals(List.of(v), pilote.obtenirVol());
        assertEquals(List.of(v), hotesse.obtenirVol());
        assertEquals(2, v.getEquipage().size());
    }

    @Test
    void obtenirVolParNumero() {
        vol("V1", 8, 9);
        assertTrue(Vol.obtenirVol("V1").contains("V1"));
        assertThrows(IllegalArgumentException.class, () -> Vol.obtenirVol("NOPE"));
    }

    @Test
    void planifierVolsSurUneJournee() {
        Vol tard = new Vol("V2", cdg, nce, JOUR.atTime(18, 0), JOUR.atTime(19, 0), 80);
        Vol tot = new Vol("V1", cdg, nce, JOUR.atTime(6, 0), JOUR.atTime(7, 0), 80);
        Vol autreJour = new Vol("V3", cdg, nce, JOUR.plusDays(1).atTime(6, 0), JOUR.plusDays(1).atTime(7, 0), 80);
        Vol.planifierVols(List.of(tard, tot, autreJour));

        assertEquals(List.of(tot, tard), Vol.planning(JOUR));
        assertTrue(cdg.getDeparts().contains(tot));
        assertTrue(nce.getArrivees().contains(tot));
    }

    @Test
    void annulerVolAnnuleLesReservations() {
        Vol v = vol("V1", 8, 9);
        Reservation r = passager.reserverVol(v);
        Vol.annulerVol("V1");

        assertEquals(EtatVol.ANNULE, v.getEtat());
        assertEquals(StatutReservation.ANNULEE, r.getStatut());
        assertTrue(Vol.planning(JOUR).isEmpty());
        assertThrows(IllegalStateException.class, () -> passager.reserverVol(v));
    }

    @Test
    void modifierVol() {
        Vol v = vol("V1", 8, 9);
        v.modifierVol(JOUR.atTime(10, 0), JOUR.atTime(11, 0));
        assertEquals(JOUR.atTime(10, 0), v.getDateHeureDepart());
        assertThrows(IllegalArgumentException.class, () -> v.modifierVol(JOUR.atTime(12, 0), JOUR.atTime(11, 0)));
    }

    @Test
    void volInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vol("X", cdg, cdg, JOUR.atTime(8, 0), JOUR.atTime(9, 0), 10));
        assertThrows(IllegalArgumentException.class,
                () -> new Vol("X", cdg, nce, JOUR.atTime(9, 0), JOUR.atTime(8, 0), 10));
    }

    @Test
    void crudVol() {
        vol("V1", 8, 9);
        assertThrows(IllegalArgumentException.class, () -> vol("V1", 10, 11));
        assertTrue(Vol.supprimer("V1"));
        assertTrue(Vol.lister().isEmpty());
    }
}
