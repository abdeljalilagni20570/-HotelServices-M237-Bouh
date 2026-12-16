package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation refusee = reservationService.reserver(ch101, demandeC02, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);

        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertAll(
                () -> assertNull(refusee),
                () -> assertTrue(annulee),
                () -> assertNotNull(r2),
                () -> assertTrue(reservationService.getReservations().contains(r2)),
                () -> assertEquals(3, notif.getNotifications().size())
        );
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);
        Demande periode1 = new Demande(
                LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2);
        Demande periode2 = new Demande(
                LocalDate.of(2027, 8, 10), LocalDate.of(2027, 8, 15), 2);

        Reservation c01a = reservationService.reserver(ch101, periode1, "C01");
        Reservation c01b = reservationService.reserver(ch101, periode2, "C01");
        Reservation c02 = reservationService.reserver(ch102, periode1, "C02");

        List<Reservation> toutes = reservationService.getReservations();
        List<Reservation> pourC01 = toutes.stream()
                .filter(r -> r.appartientA("C01")).toList();
        List<Reservation> pourC02 = toutes.stream()
                .filter(r -> r.appartientA("C02")).toList();

        assertAll(
                () -> assertEquals(2, pourC01.size()),
                () -> assertTrue(pourC01.contains(c01a)),
                () -> assertTrue(pourC01.contains(c01b)),
                () -> assertEquals(1, pourC02.size()),
                () -> assertTrue(pourC02.contains(c02)),
                () -> assertEquals(3, toutes.size()),
                () -> assertNull(reservationService.consulter(c02.getId(), "C01", false))
        );
    }
}