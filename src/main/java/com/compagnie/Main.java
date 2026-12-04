package com.compagnie;

import com.compagnie.model.*;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Aeroport cdg = Aeroport.ajouter(new Aeroport("CDG", "Paris", "Paris-Charles de Gaulle"));
        Aeroport nce = Aeroport.ajouter(new Aeroport("NCE", "Nice", "Nice Côte d'Azur"));
        Aeroport tun = Aeroport.ajouter(new Aeroport("TUN", "Tunis", "Tunis-Carthage"));

        Avion a320 = Avion.ajouter(new Avion("F-HAAA", "Airbus A320", 180));
        Avion b737 = Avion.ajouter(new Avion("F-HBBB", "Boeing 737", 160));

        Pilote pilote = Pilote.ajouter(new Pilote("P1", "Alice Martin", "Paris", "alice@mail.fr",
                "E001", LocalDate.of(2015, 3, 1), "ATPL-123", 8500));
        PersonnelCabine hotesse = PersonnelCabine.ajouter(new PersonnelCabine("C1", "Karim Ben Ali", "Paris",
                "karim@mail.fr", "E002", LocalDate.of(2019, 6, 15), "Chef de cabine"));

        LocalDate jour = LocalDate.of(2026, 12, 10);
        Vol af100 = new Vol("AF100", cdg, nce, jour.atTime(8, 0), jour.atTime(9, 30), 120);
        Vol af200 = new Vol("AF200", cdg, tun, jour.atTime(11, 0), jour.atTime(13, 30), 250);
        Vol.planifierVols(List.of(af100, af200));

        a320.affecterVol(af100);
        b737.affecterVol(af200);
        pilote.affecterVol(af100);
        hotesse.affecterVol(af100);

        System.out.println("A320 dispo 9h-10h ? " + a320.verifierDisponibilite(
                jour.atTime(9, 0), jour.atTime(10, 0)));

        Passager p1 = Passager.ajouter(new Passager("PA1", "Sara Dupont", "Lyon", "0600000000", "FR123456"));
        Passager p2 = Passager.ajouter(new Passager("PA2", "Omar Haddad", "Tunis", "0611111111", "TN987654"));

        Reservation r1 = p1.reserverVol(af100);
        r1.confirmerReservation();
        Reservation r2 = p2.reserverVol(af200);
        r2.confirmerReservation();
        Reservation r3 = p2.reserverVol(af100);
        r3.confirmerReservation();

        System.out.println(p1.obtenirInfos());
        System.out.println("Rôle de P1 : " + Employe.obtenirRole("P1"));
        System.out.println(p1.obtenirReservations(r1.getNumeroReservation()));
        System.out.println(Vol.obtenirVol("AF100"));
        System.out.println("Passagers AF100 : " + af100.listingPassager().stream().map(Personne::getNom).toList());
        System.out.println("Planning du " + jour + " :");
        Vol.planning(jour).forEach(v -> System.out.println("  " + v.getNumeroVol() + " " + v.getDateHeureDepart()));

        System.out.println();
        System.out.println(Statistiques.genererRapport());
    }
}
