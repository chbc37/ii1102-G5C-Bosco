package com.compagnie;

import com.compagnie.model.Vol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImportVolsTest {

    private static final String ENTETE = "Code;Dep;Arriv;DateDepart;DateArrivee;Tarif\n";

    @Test
    void fichierVideDonneUneListeVide(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, "");

        List<Vol> vols = Compagnie.importFlights(csv);

        assertTrue(vols.isEmpty());
    }

    @Test
    void importeUneLigneBienFormee(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, ENTETE
                + "TO350;Paris;Rome;2026-12-25T10:15;2026-12-25T12:20;90.0\n");

        List<Vol> vols = Compagnie.importFlights(csv);

        assertEquals(1, vols.size());
        Vol vol = vols.get(0);
        assertEquals("TO350", vol.getNumeroVol());
        assertEquals("Paris", vol.getOrigine().getVille());
        assertEquals("Rome", vol.getDestination().getVille());
        assertEquals(90.0, vol.getTarif(), 0.001);
    }

    @Test
    void importIgnoreLesLignesMalFormees(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, ENTETE
                + "TO350;Paris;Rome;2026-12-25T10:15;2026-12-25T12:20;90.0\n"
                + "TO351;Paris;Rome;2026-12-25T13:00;2026-12-25T15:05;abc\n"
                + "TO352;Lyon;Prague\n"
                + "ligne-invalide\n");

        List<Vol> vols = Compagnie.importFlights(csv);

        assertEquals(1, vols.size());
        assertEquals("TO350", vols.get(0).getNumeroVol());
    }

    @Test
    void volEnDoubleGardeUneSeuleFois(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, ENTETE
                + "TO350;Paris;Rome;2026-12-25T10:15;2026-12-25T12:20;90.0\n"
                + "TO350;Paris;Rome;2026-12-25T10:15;2026-12-25T12:20;120.0\n");

        List<Vol> vols = Compagnie.importFlights(csv);

        assertEquals(1, vols.size());
        assertEquals(90.0, vols.get(0).getTarif(), 0.001);
    }

    @Test
    void lesAccentsSontConserves(@TempDir Path dossier) throws IOException {
        Path csv = dossier.resolve("Vols.csv");
        Files.writeString(csv, ENTETE
                + "TO761;Béziers;Montréal;2026-12-25T12:25;2026-12-25T20:40;450.0\n");

        List<Vol> vols = Compagnie.importFlights(csv);

        assertEquals(1, vols.size());
        assertEquals("Béziers", vols.get(0).getOrigine().getVille());
        assertEquals("Montréal", vols.get(0).getDestination().getVille());
    }
}