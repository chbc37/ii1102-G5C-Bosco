package com.compagnie.model;

import com.compagnie.util.Registre;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PersonnelCabine extends Employe {

    private static final Registre<PersonnelCabine> REGISTRE = new Registre<>(PersonnelCabine::getIdentifiant);

    private String qualification;

    public PersonnelCabine(String identifiant, String nom, String adresse, String contact,
                           String numeroEmploye, LocalDate dateEmbauche, String qualification) {
        super(identifiant, nom, adresse, contact, numeroEmploye, dateEmbauche);
        this.qualification = qualification;
    }

    @Override
    public String obtenirRole() { return "Personnel cabine"; }

    @Override
    public String obtenirInfos() {
        return super.obtenirInfos() + ", Qualification: " + qualification;
    }

    // ---- CRUD ----
    public static PersonnelCabine ajouter(PersonnelCabine p) { return REGISTRE.ajouter(p); }
    public static Optional<PersonnelCabine> chercher(String identifiant) { return REGISTRE.chercher(identifiant); }
    public static PersonnelCabine modifier(PersonnelCabine p) { return REGISTRE.modifier(p); }
    public static boolean supprimer(String identifiant) { return REGISTRE.supprimer(identifiant); }
    public static List<PersonnelCabine> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
