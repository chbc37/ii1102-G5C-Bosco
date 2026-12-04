package com.compagnie.model;

import com.compagnie.util.Registre;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Avion {

    private static final Registre<Avion> REGISTRE = new Registre<>(Avion::getImmatriculation);

    private final String immatriculation;
    private String modele;
    private int capacite;
    private final List<Vol> vols = new ArrayList<>();

    public Avion(String immatriculation, String modele, int capacite) {
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
        this.immatriculation = immatriculation;
        this.modele = modele;
        this.capacite = capacite;
    }


    public void affecterVol(Vol vol) {
        if (!verifierDisponibilite(vol.getDateHeureDepart(), vol.getDateHeureArrivee(), vol)) {
            throw new IllegalStateException("L'avion " + immatriculation
                    + " n'est pas disponible pour le vol " + vol.getNumeroVol());
        }
        if (vol.getAvion() != null && vol.getAvion() != this) {
            vol.getAvion().vols.remove(vol);
        }
        if (!vols.contains(vol)) {
            vols.add(vol);
        }
        vol.setAvion(this);
    }


    public boolean verifierDisponibilite(LocalDateTime debut, LocalDateTime fin) {
        return verifierDisponibilite(debut, fin, null);
    }

    boolean verifierDisponibilite(LocalDateTime debut, LocalDateTime fin, Vol ignore) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException("Créneau invalide");
        }
        return vols.stream()
                .filter(v -> v != ignore && v.getEtat() != EtatVol.ANNULE)
                .noneMatch(v -> debut.isBefore(v.getDateHeureArrivee()) && fin.isAfter(v.getDateHeureDepart()));
    }


    public static List<Avion> avionsDisponibles(LocalDateTime debut, LocalDateTime fin) {
        return REGISTRE.lister().stream()
                .filter(a -> a.verifierDisponibilite(debut, fin))
                .collect(Collectors.toList());
    }

    void retirerVol(Vol vol) { vols.remove(vol); }

    // ---- CRUD ----
    public static Avion ajouter(Avion a) { return REGISTRE.ajouter(a); }
    public static Optional<Avion> chercher(String immatriculation) { return REGISTRE.chercher(immatriculation); }
    public static Avion modifier(Avion a) { return REGISTRE.modifier(a); }
    public static boolean supprimer(String immatriculation) { return REGISTRE.supprimer(immatriculation); }
    public static List<Avion> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getImmatriculation() { return immatriculation; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public List<Vol> getVols() { return Collections.unmodifiableList(vols); }

    @Override
    public String toString() {
        return "Avion " + immatriculation + " (" + modele + ", " + capacite + " places)";
    }
}
