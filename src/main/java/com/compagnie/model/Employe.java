package com.compagnie.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class Employe extends Personne {

    private String numeroEmploye;
    private LocalDate dateEmbauche;
    private final List<Vol> vols = new ArrayList<>();

    protected Employe(String identifiant, String nom, String adresse, String contact,
                      String numeroEmploye, LocalDate dateEmbauche) {
        super(identifiant, nom, adresse, contact);
        this.numeroEmploye = numeroEmploye;
        this.dateEmbauche = dateEmbauche;
    }

    public abstract String obtenirRole();

    public static String obtenirRole(String identifiant) {
        Optional<? extends Employe> employe = Pilote.chercher(identifiant);
        if (employe.isEmpty()) {
            employe = PersonnelCabine.chercher(identifiant);
        }
        return employe.map(Employe::obtenirRole)
                .orElseThrow(() -> new IllegalArgumentException("Aucun employé avec l'identifiant " + identifiant));
    }

    public void affecterVol(Vol vol) {
        if (vol == null) {
            throw new IllegalArgumentException("Le vol ne peut pas être null");
        }
        if (!vols.contains(vol)) {
            vols.add(vol);
            vol.ajouterEquipage(this);
        }
    }

    public List<Vol> obtenirVol() {
        return Collections.unmodifiableList(vols);
    }

    void retirerVol(Vol vol) {
        vols.remove(vol);
    }

    @Override
    public String obtenirInfos() {
        return super.obtenirInfos() + ", N° employé: " + numeroEmploye
                + ", Date d'embauche: " + dateEmbauche + ", Rôle: " + obtenirRole();
    }

    public String getNumeroEmploye() { return numeroEmploye; }
    public void setNumeroEmploye(String numeroEmploye) { this.numeroEmploye = numeroEmploye; }
    public LocalDate getDateEmbauche() { return dateEmbauche; }
    public void setDateEmbauche(LocalDate dateEmbauche) { this.dateEmbauche = dateEmbauche; }
}
