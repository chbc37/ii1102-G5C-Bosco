package com.compagnie.model;

import com.compagnie.util.Registre;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Reservation {

    private static final Registre<Reservation> REGISTRE = new Registre<>(Reservation::getNumeroReservation);
    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    private final String numeroReservation;
    private final LocalDateTime dateReservation;
    private StatutReservation statut;
    private final Passager passager;
    private final List<Vol> vols = new ArrayList<>();

    public Reservation(String numeroReservation, Passager passager, List<Vol> vols) {
        if (passager == null) {
            throw new IllegalArgumentException("Le passager est obligatoire");
        }
        if (vols == null || vols.isEmpty()) {
            throw new IllegalArgumentException("Une réservation doit contenir au moins un vol");
        }
        for (Vol v : vols) {
            if (v.getEtat() == EtatVol.ANNULE) {
                throw new IllegalStateException("Le vol " + v.getNumeroVol() + " est annulé");
            }
        }
        this.numeroReservation = numeroReservation;
        this.passager = passager;
        this.dateReservation = LocalDateTime.now();
        this.statut = StatutReservation.EN_ATTENTE;
        this.vols.addAll(vols);
        this.vols.forEach(v -> v.ajouterReservation(this));
    }

    static String genererNumero() {
        return String.format("RES-%04d", COMPTEUR.incrementAndGet());
    }

    public void confirmerReservation() {
        if (statut == StatutReservation.ANNULEE) {
            throw new IllegalStateException("Impossible de confirmer une réservation annulée");
        }
        if (statut == StatutReservation.CONFIRMEE) {
            return;
        }
        for (Vol v : vols) {
            if (v.getEtat() == EtatVol.ANNULE) {
                throw new IllegalStateException("Le vol " + v.getNumeroVol() + " est annulé");
            }
            if (v.placesDisponibles() <= 0) {
                throw new IllegalStateException("Plus de places disponibles sur le vol " + v.getNumeroVol());
            }
        }
        statut = StatutReservation.CONFIRMEE;
    }

    public void annulerReservation() {
        statut = StatutReservation.ANNULEE;
    }


    public void modifierReservation(List<Vol> nouveauxVols) {
        if (statut == StatutReservation.ANNULEE) {
            throw new IllegalStateException("Impossible de modifier une réservation annulée");
        }
        if (nouveauxVols == null || nouveauxVols.isEmpty()) {
            throw new IllegalArgumentException("Une réservation doit contenir au moins un vol");
        }
        vols.forEach(v -> v.retirerReservation(this));
        vols.clear();
        vols.addAll(nouveauxVols);
        vols.forEach(v -> v.ajouterReservation(this));
        statut = StatutReservation.EN_ATTENTE;
    }

    public double getPrix() {
        return vols.stream().mapToDouble(Vol::getTarif).sum();
    }

    public String obtenirInfos() {
        String listeVols = vols.stream().map(Vol::getNumeroVol).collect(Collectors.joining(", "));
        return "Réservation " + numeroReservation + " du " + dateReservation.toLocalDate()
                + " - Passager: " + passager.getNom() + " - Vols: [" + listeVols + "]"
                + " - Statut: " + statut + " - Prix: " + getPrix();
    }

    // ---- CRUD ----
    public static Reservation ajouter(Reservation r) { return REGISTRE.ajouter(r); }
    public static Optional<Reservation> chercher(String numero) { return REGISTRE.chercher(numero); }
    public static Reservation modifier(Reservation r) { return REGISTRE.modifier(r); }
    public static boolean supprimer(String numero) {
        chercher(numero).ifPresent(r -> r.vols.forEach(v -> v.retirerReservation(r)));
        return REGISTRE.supprimer(numero);
    }
    public static List<Reservation> lister() { return REGISTRE.lister(); }
    public static void vider() { REGISTRE.vider(); }

    public String getNumeroReservation() { return numeroReservation; }
    public LocalDateTime getDateReservation() { return dateReservation; }
    public StatutReservation getStatut() { return statut; }
    public Passager getPassager() { return passager; }
    public List<Vol> getVols() { return Collections.unmodifiableList(vols); }

    @Override
    public String toString() { return obtenirInfos(); }
}
