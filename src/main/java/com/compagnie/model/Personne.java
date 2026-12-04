package com.compagnie.model;

import java.util.Objects;

public abstract class Personne {

    private final String identifiant;
    private String nom;
    private String adresse;
    private String contact;

    protected Personne(String identifiant, String nom, String adresse, String contact) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("L'identifiant est obligatoire");
        }
        this.identifiant = identifiant;
        this.nom = nom;
        this.adresse = adresse;
        this.contact = contact;
    }

    public String obtenirInfos() {
        return "Identifiant: " + identifiant + ", Nom: " + nom + ", Adresse: " + adresse + ", Contact: " + contact;
    }

    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return identifiant.equals(((Personne) o).identifiant);
    }

    @Override
    public int hashCode() { return Objects.hash(identifiant); }

    @Override
    public String toString() { return obtenirInfos(); }
}
