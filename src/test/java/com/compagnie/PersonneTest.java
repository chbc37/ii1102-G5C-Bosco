package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonneTest extends BaseTest {

    @Test
    void obtenirInfosContientLesInformations() {
        String infos = pilote.obtenirInfos();
        assertTrue(infos.contains("Alice"));
        assertTrue(infos.contains("ATPL"));
        assertTrue(passager.obtenirInfos().contains("FR1"));
    }

    @Test
    void obtenirRoleParIdentifiant() {
        assertEquals("Pilote", Employe.obtenirRole("P1"));
        assertEquals("Personnel cabine", Employe.obtenirRole("C1"));
        assertThrows(IllegalArgumentException.class, () -> Employe.obtenirRole("INCONNU"));
    }

    @Test
    void crudPassager() {
        Passager p = Passager.ajouter(new Passager("PA2", "Omar", "Tunis", "07", "TN1"));
        assertTrue(Passager.chercher("PA2").isPresent());
        assertThrows(IllegalArgumentException.class,
                () -> Passager.ajouter(new Passager("PA2", "Doublon", "", "", "")));

        p.setNom("Omar H.");
        Passager.modifier(p);
        assertEquals("Omar H.", Passager.chercher("PA2").orElseThrow().getNom());

        assertTrue(Passager.supprimer("PA2"));
        assertFalse(Passager.chercher("PA2").isPresent());
        assertFalse(Passager.supprimer("PA2"));
    }

    @Test
    void crudPilote() {
        assertEquals(1, Pilote.lister().size());
        assertThrows(IllegalArgumentException.class, () -> Pilote.modifier(
                new Pilote("X", "X", "", "", "", null, "", 0)));
        assertTrue(Pilote.supprimer("P1"));
        assertTrue(Pilote.lister().isEmpty());
    }

    @Test
    void identifiantObligatoire() {
        assertThrows(IllegalArgumentException.class, () -> new Passager(" ", "n", "a", "c", "p"));
    }
}
