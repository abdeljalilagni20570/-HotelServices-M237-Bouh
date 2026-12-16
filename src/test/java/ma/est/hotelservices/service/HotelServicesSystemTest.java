
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HotelServicesSystemTest {

    private DisponibiliteService disponibiliteService;
    private NotificationService notificationService;
    private ReservationService reservationService;
    private RechercheService rechercheService;

    @BeforeEach
    void preparer() {
        disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();

        reservationService = new ReservationService(
            disponibiliteService,
            notificationService
        );

        rechercheService = new RechercheService();
    }

    // Test 1 : parcours complet client et réception
    @Test
    void parcoursCompletClientEtReception() {

        List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4)
        );

        Demande sejour = new Demande(
            LocalDate.of(2027, 7, 10),
            LocalDate.of(2027, 7, 15),
            2
        );

        // 1. Recherche initiale
        List<Chambre> dispoAvant = rechercheService.rechercher(
            catalogue,
            sejour,
            reservationService.getReservations(),
            disponibiliteService
        );

        // 2. C01 réserve la première chambre disponible
        Reservation r1 = reservationService.reserver(
            dispoAvant.get(0), sejour, "C01"
        );

        // 3. C02 tente de réserver la même chambre
        Reservation r2 = reservationService.reserver(
            catalogue.get(0), sejour, "C02"
        );

        // 4. La réception annule la réservation de C01
        boolean annulee = reservationService.annuler(
            r1.getId(), "RECEPTION", true
        );

        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = rechercheService.rechercher(
            catalogue,
            sejour,
            reservationService.getReservations(),
            disponibiliteService
        );

        assertAll(
            () -> assertEquals(2, dispoAvant.size()),
            () -> assertNotNull(r1),
            () -> assertNull(r2),
            () -> assertTrue(annulee),
            () -> assertEquals(2, dispoApres.size()),
            () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    // Test 2 : erreurs métier puis réservation alternative
    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {

        List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4)
        );

        // 1. Première recherche avec des dates invalides
        Demande demandeInvalide = new Demande(
            LocalDate.of(2027, 9, 15),
            LocalDate.of(2027, 9, 10),
            4
        );

        List<Chambre> resultatInvalide = rechercheService.rechercher(
            catalogue,
            demandeInvalide,
            reservationService.getReservations(),
            disponibiliteService
        );

        // 2. Recherche corrigée pour 4 personnes
        Demande demandeCorrigee = new Demande(
            LocalDate.of(2027, 9, 10),
            LocalDate.of(2027, 9, 14),
            4
        );

        List<Chambre> resultatCorrige = rechercheService.rechercher(
            catalogue,
            demandeCorrigee,
            reservationService.getReservations(),
            disponibiliteService
        );

        // 3. Tentative de réservation sur CH101
        Reservation refus = reservationService.reserver(
            catalogue.get(0), demandeCorrigee, "C03"
        );

        // 4. Réservation finale sur CH102
        Reservation alternative = reservationService.reserver(
            catalogue.get(1), demandeCorrigee, "C03"
        );

        assertAll(
            () -> assertEquals(0, resultatInvalide.size()),
            () -> assertEquals(1, resultatCorrige.size()),
            () -> assertEquals("CH102", resultatCorrige.get(0).getNumero()),
            () -> assertNull(refus),
            () -> assertNotNull(alternative),
            () -> assertEquals("CH102", alternative.getNumeroChambre()),
            () -> assertEquals(1, notificationService.getNotifications().size())
        );
    }

    // Test 3 : performance sur un catalogue de 500 chambres
    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {

        List<Chambre> catalogue = new ArrayList<>();

        // Création des 500 chambres
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                String.format("CH%03d", i), 2
            ));
        }

        Demande demande = new Demande(
            LocalDate.of(2027, 10, 1),
            LocalDate.of(2027, 10, 5),
            2
        );

        // Création de 200 réservations actives
        for (int i = 0; i < 200; i++) {
            Reservation reservation = reservationService.reserver(
                catalogue.get(i), demande, "C" + i
            );

            assertNotNull(reservation);
        }

        assertEquals(200, reservationService.getReservations().size());

        // Recherche limitée à 100 millisecondes
        assertTimeout(Duration.ofMillis(100), () -> {

            List<Chambre> resultat = rechercheService.rechercher(
                catalogue,
                demande,
                reservationService.getReservations(),
                disponibiliteService
            );

            assertEquals(300, resultat.size());
        });
    }
}
