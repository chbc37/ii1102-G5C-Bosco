package com.compagnie.model;

import com.compagnie.util.Registre;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Pilote extends Employe {

    private static final Registre<Pilote> REGISTRE = new Registre<>(Pilote::getIdentifiant);

    private String licence;
    private int heuresDeVol;

    public Pilote(String identifiant, String nom, String adresse, String contact,
                  String numeroEmploye, LocalDate dateEmbauche, String licence, int heuresDeVol) {
        super(identifiant, nom, adresse, contact, numeroEmploye, dateEmbauche);
        this.licence = licence;
        this.heuresDeVol = heuresDeVol;
    }

    @Override
    public String obtenirRole() { return "Pilote"; }

    @Override
    public String obtenirInfos() {
        return super.obtenirInfos() + ", Licence: " + licence + ", Heures de vol: " + heuresDeVol;
    }

    // ---- CRUD ----
    public static Pilote ajouter(Pilote p) { return REGISTRE.ajouter(p); }
    public static Optional<Pilote> chercher(String identifiant) { return REGISTRE.chercher(identifiant); }
    public static Pilote modifier(Pilote p) { return REGISTRE.modifier(p); }
    public static boolean supprimer(String identifiant) { return REGISTRE.supprimer(identifiant); }
    public static List<Pilote> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getLicence() { return licence; }
    public void setLicence(String licence) { this.licence = licence; }
    public int getHeuresDeVol() { return heuresDeVol; }
    public void setHeuresDeVol(int heuresDeVol) { this.heuresDeVol = heuresDeVol; }
}
