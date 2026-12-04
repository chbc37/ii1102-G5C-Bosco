package com.compagnie.model;

import com.compagnie.util.Registre;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Aeroport {

    private static final Registre<Aeroport> REGISTRE = new Registre<>(Aeroport::getNom);

    private final String nom;
    private String ville;
    private String description;
    private final List<Vol> departs = new ArrayList<>();
    private final List<Vol> arrivees = new ArrayList<>();

    public Aeroport(String nom, String ville, String description) {
        this.nom = nom;
        this.ville = ville;
        this.description = description;
    }

    public void affecterVol(Vol vol) {
        boolean concerne = false;
        if (vol.getOrigine() == this) {
            if (!departs.contains(vol)) departs.add(vol);
            concerne = true;
        }
        if (vol.getDestination() == this) {
            if (!arrivees.contains(vol)) arrivees.add(vol);
            concerne = true;
        }
        if (!concerne) {
            throw new IllegalArgumentException("Le vol " + vol.getNumeroVol() + " ne passe pas par l'aéroport " + nom);
        }
    }

    // ---- CRUD ----
    public static Aeroport ajouter(Aeroport a) { return REGISTRE.ajouter(a); }
    public static Optional<Aeroport> chercher(String nom) { return REGISTRE.chercher(nom); }
    public static Aeroport modifier(Aeroport a) { return REGISTRE.modifier(a); }
    public static boolean supprimer(String nom) { return REGISTRE.supprimer(nom); }
    public static List<Aeroport> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Vol> getDeparts() { return Collections.unmodifiableList(departs); }
    public List<Vol> getArrivees() { return Collections.unmodifiableList(arrivees); }

    @Override
    public String toString() { return nom + " (" + ville + ")"; }
}
