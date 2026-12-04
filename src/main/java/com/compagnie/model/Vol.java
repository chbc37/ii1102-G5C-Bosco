package com.compagnie.model;

import com.compagnie.util.Registre;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class Vol {

    private static final Registre<Vol> REGISTRE = new Registre<>(Vol::getNumeroVol);

    private final String numeroVol;
    private Aeroport origine;
    private Aeroport destination;
    private LocalDateTime dateHeureDepart;
    private LocalDateTime dateHeureArrivee;
    private EtatVol etat;
    private double tarif;
    private Avion avion;
    private final List<Employe> equipage = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public Vol(String numeroVol, Aeroport origine, Aeroport destination,
               LocalDateTime dateHeureDepart, LocalDateTime dateHeureArrivee, double tarif) {
        if (numeroVol == null || numeroVol.isBlank()) {
            throw new IllegalArgumentException("Le numéro de vol est obligatoire");
        }
        if (origine == null || destination == null || origine == destination) {
            throw new IllegalArgumentException("Origine et destination doivent être deux aéroports différents");
        }
        verifierCreneau(dateHeureDepart, dateHeureArrivee);
        this.numeroVol = numeroVol;
        this.origine = origine;
        this.destination = destination;
        this.dateHeureDepart = dateHeureDepart;
        this.dateHeureArrivee = dateHeureArrivee;
        this.tarif = tarif;
        this.etat = EtatVol.PLANIFIE;
    }

    private static void verifierCreneau(LocalDateTime depart, LocalDateTime arrivee) {
        if (depart == null || arrivee == null || !arrivee.isAfter(depart)) {
            throw new IllegalArgumentException("L'arrivée doit être postérieure au départ");
        }
    }

    // ---------- Gestion des vols ----------

    public Vol planifierVol() {
        REGISTRE.ajouter(this);
        etat = EtatVol.PLANIFIE;
        origine.affecterVol(this);
        destination.affecterVol(this);
        return this;
    }


    public static List<Vol> planifierVols(List<Vol> vols) {
        vols.forEach(Vol::planifierVol);
        return vols;
    }


    public static List<Vol> planning(LocalDate jour) {
        return REGISTRE.lister().stream()
                .filter(v -> v.etat != EtatVol.ANNULE)
                .filter(v -> v.dateHeureDepart.toLocalDate().equals(jour))
                .sorted(Comparator.comparing(Vol::getDateHeureDepart))
                .collect(Collectors.toList());
    }

    public static String obtenirVol(String numeroVol) {
        return chercher(numeroVol)
                .map(Vol::obtenirInfos)
                .orElseThrow(() -> new IllegalArgumentException("Aucun vol " + numeroVol));
    }


    public static void annulerVol(String numeroVol) {
        chercher(numeroVol)
                .orElseThrow(() -> new IllegalArgumentException("Aucun vol " + numeroVol))
                .annulerVol();
    }

    public void annulerVol() {
        etat = EtatVol.ANNULE;
        new ArrayList<>(reservations).forEach(Reservation::annulerReservation);
    }

    public void modifierVol(LocalDateTime nouveauDepart, LocalDateTime nouvelleArrivee) {
        if (etat == EtatVol.ANNULE) {
            throw new IllegalStateException("Impossible de modifier un vol annulé");
        }
        verifierCreneau(nouveauDepart, nouvelleArrivee);
        if (avion != null && !avion.verifierDisponibilite(nouveauDepart, nouvelleArrivee, this)) {
            throw new IllegalStateException("L'avion " + avion.getImmatriculation() + " n'est pas disponible sur ce créneau");
        }
        this.dateHeureDepart = nouveauDepart;
        this.dateHeureArrivee = nouvelleArrivee;
    }


    public List<Passager> listingPassager() {
        return reservations.stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .map(Reservation::getPassager)
                .distinct()
                .collect(Collectors.toList());
    }


    public long nombrePassagersConfirmes() {
        return reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .map(Reservation::getPassager)
                .distinct()
                .count();
    }


    public int placesDisponibles() {
        if (avion == null) return 0;
        return (int) (avion.getCapacite() - nombrePassagersConfirmes());
    }

    public boolean equipageComplet() {
        boolean pilote = equipage.stream().anyMatch(e -> e instanceof Pilote);
        boolean cabine = equipage.stream().anyMatch(e -> e instanceof PersonnelCabine);
        return pilote && cabine;
    }

    public String obtenirInfos() {
        return "Vol " + numeroVol + " : " + origine + " -> " + destination
                + " | Départ: " + dateHeureDepart + " | Arrivée: " + dateHeureArrivee
                + " | État: " + etat
                + " | Avion: " + (avion == null ? "non affecté" : avion.getImmatriculation())
                + " | Équipage: " + equipage.size()
                + " | Passagers: " + listingPassager().size();
    }

    // ---------- liens internes ----------
    void ajouterEquipage(Employe e) {
        if (!equipage.contains(e)) {
            equipage.add(e);
            e.affecterVol(this);
        }
    }

    void ajouterReservation(Reservation r) {
        if (!reservations.contains(r)) reservations.add(r);
    }

    void retirerReservation(Reservation r) { reservations.remove(r); }

    void setAvion(Avion avion) { this.avion = avion; }

    // ---- CRUD ----
    public static Vol ajouter(Vol v) { return v.planifierVol(); }
    public static Optional<Vol> chercher(String numeroVol) { return REGISTRE.chercher(numeroVol); }
    public static Vol modifier(Vol v) { return REGISTRE.modifier(v); }
    public static boolean supprimer(String numeroVol) {
        chercher(numeroVol).ifPresent(v -> {
            if (v.avion != null) v.avion.retirerVol(v);
            v.equipage.forEach(e -> e.retirerVol(v));
        });
        return REGISTRE.supprimer(numeroVol);
    }
    public static List<Vol> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    // ---- accesseurs ----
    public String getNumeroVol() { return numeroVol; }
    public Aeroport getOrigine() { return origine; }
    public Aeroport getDestination() { return destination; }
    public LocalDateTime getDateHeureDepart() { return dateHeureDepart; }
    public LocalDateTime getDateHeureArrivee() { return dateHeureArrivee; }
    public EtatVol getEtat() { return etat; }
    public void setEtat(EtatVol etat) { this.etat = etat; }
    public double getTarif() { return tarif; }
    public void setTarif(double tarif) { this.tarif = tarif; }
    public Avion getAvion() { return avion; }
    public List<Employe> getEquipage() { return Collections.unmodifiableList(equipage); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }

    @Override
    public String toString() { return obtenirInfos(); }
}
