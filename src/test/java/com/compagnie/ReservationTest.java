package com.compagnie;

import com.compagnie.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest extends BaseTest {

    @Test
    void reserverPlusieursVols() {
        Vol v1 = vol("V1", 8, 9);
        Vol v2 = vol("V2", 12, 13);
        Reservation r = passager.reserverVol(v1, v2);

        assertEquals(2, r.getVols().size());
        assertEquals(StatutReservation.EN_ATTENTE, r.getStatut());
        assertEquals(200, r.getPrix());
        assertTrue(Reservation.chercher(r.getNumeroReservation()).isPresent());
        assertEquals(List.of(passager), v1.listingPassager());
    }

    @Test
    void obtenirEtAnnulerReservation() {
        Vol v1 = vol("V1", 8, 9);
        Reservation r = passager.reserverVol(v1);
        String num = r.getNumeroReservation();

        assertTrue(passager.obtenirReservations(num).contains(num));
        passager.annulerReservation(num);
        assertEquals(StatutReservation.ANNULEE, r.getStatut());
        assertTrue(v1.listingPassager().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> passager.annulerReservation("RES-INCONNUE"));
    }

    @Test
    void confirmationRespecteLaCapacite() {
        Vol v1 = vol("V1", 8, 9);
        avion.affecterVol(v1); // capacité 2

        Passager p2 = Passager.ajouter(new Passager("PA2", "B", "", "", ""));
        Passager p3 = Passager.ajouter(new Passager("PA3", "C", "", "", ""));
        passager.reserverVol(v1).confirmerReservation();
        p2.reserverVol(v1).confirmerReservation();
        Reservation r3 = p3.reserverVol(v1);

        assertEquals(0, v1.placesDisponibles());
        assertThrows(IllegalStateException.class, r3::confirmerReservation);
    }

    @Test
    void confirmationImpossibleSansAvion() {
        Vol v1 = vol("V1", 8, 9);
        Reservation r = passager.reserverVol(v1);
        assertThrows(IllegalStateException.class, r::confirmerReservation);
    }

    @Test
    void modifierReservation() {
        Vol v1 = vol("V1", 8, 9);
        Vol v2 = vol("V2", 12, 13);
        Reservation r = passager.reserverVol(v1);
        r.modifierReservation(List.of(v2));

        assertEquals(List.of(v2), r.getVols());
        assertTrue(v1.listingPassager().isEmpty());
        assertEquals(1, v2.listingPassager().size());
    }

    @Test
    void reservationSansVolRefusee() {
        assertThrows(IllegalArgumentException.class, () -> passager.reserverVol(List.of()));
    }
}
