package com.compagnie;

import com.compagnie.model.EtatVol;
import com.compagnie.model.Reservation;
import com.compagnie.model.StatutReservation;
import com.compagnie.model.Vol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Bonus : statistiques et rapports de la compagnie. */
public final class Statistiques {

    private Statistiques() { }

    /** Nombre de vols non annulés. */
    public static long nombreVols() {
        return Vol.lister().stream().filter(v -> v.getEtat() != EtatVol.ANNULE).count();
    }

    /** Nombre total de passagers transportés (confirmés, sur des vols non annulés). */
    public static long passagersTransportes() {
        return Vol.lister().stream()
                .filter(v -> v.getEtat() != EtatVol.ANNULE)
                .mapToLong(Vol::nombrePassagersConfirmes)
                .sum();
    }

    /** Revenus générés par les réservations confirmées. */
    public static double revenusGeneres() {
        return Reservation.lister().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .mapToDouble(Reservation::getPrix)
                .sum();
    }

    /** Les n villes de destination les plus populaires (par nombre de passagers confirmés). */
    public static Map<String, Long> destinationsPopulaires(int n) {
        Map<String, Long> parVille = Vol.lister().stream()
                .filter(v -> v.getEtat() != EtatVol.ANNULE)
                .collect(Collectors.groupingBy(v -> v.getDestination().getVille(),
                        Collectors.summingLong(Vol::nombrePassagersConfirmes)));
        return parVille.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public static String genererRapport() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== Rapport de la compagnie =====\n");
        sb.append("Nombre de vols        : ").append(nombreVols()).append('\n');
        sb.append("Passagers transportés : ").append(passagersTransportes()).append('\n');
        sb.append(String.format("Revenus générés       : %.2f €%n", revenusGeneres()));
        sb.append("Destinations populaires :\n");
        List<Map.Entry<String, Long>> top = List.copyOf(destinationsPopulaires(3).entrySet());
        for (int i = 0; i < top.size(); i++) {
            sb.append("  ").append(i + 1).append(". ").append(top.get(i).getKey())
                    .append(" (").append(top.get(i).getValue()).append(" passagers)\n");
        }
        return sb.toString();
    }
}
