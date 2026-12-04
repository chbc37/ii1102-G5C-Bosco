package com.compagnie.model;

import com.compagnie.util.Registre;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Passager extends Personne {

    private static final Registre<Passager> REGISTRE = new Registre<>(Passager::getIdentifiant);

    private String passeport;
    private final List<Reservation> reservations = new ArrayList<>();

    public Passager(String identifiant, String nom, String adresse, String contact, String passeport) {
        super(identifiant, nom, adresse, contact);
        this.passeport = passeport;
    }

    public Reservation reserverVol(Vol... vols) {
        return reserverVol(Arrays.asList(vols));
    }

    public Reservation reserverVol(List<Vol> vols) {
        Reservation reservation = new Reservation(Reservation.genererNumero(), this, vols);
        Reservation.ajouter(reservation);
        reservations.add(reservation);
        return reservation;
    }


    public void annulerReservation(String numeroReservation) {
        trouverReservation(numeroReservation).annulerReservation();
    }


    public String obtenirReservations(String numeroReservation) {
        return trouverReservation(numeroReservation).obtenirInfos();
    }


    public List<Reservation> obtenirReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouverReservation(String numeroReservation) {
        return reservations.stream()
                .filter(r -> r.getNumeroReservation().equals(numeroReservation))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucune réservation " + numeroReservation + " pour le passager " + getIdentifiant()));
    }

    @Override
    public String obtenirInfos() {
        return super.obtenirInfos() + ", Passeport: " + passeport;
    }

    // ---- CRUD ----
    public static Passager ajouter(Passager p) { return REGISTRE.ajouter(p); }
    public static Optional<Passager> chercher(String identifiant) { return REGISTRE.chercher(identifiant); }
    public static Passager modifier(Passager p) { return REGISTRE.modifier(p); }
    public static boolean supprimer(String identifiant) { return REGISTRE.supprimer(identifiant); }
    public static List<Passager> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getPasseport() { return passeport; }
    public void setPasseport(String passeport) { this.passeport = passeport; }
}
