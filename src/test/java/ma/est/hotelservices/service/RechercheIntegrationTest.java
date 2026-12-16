package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;

    private Chambre ch101;
    private Chambre ch102;
    private Chambre ch103;
    private List<Chambre> catalogue;
    private Reservation reservationC01;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);

        ch101 = new Chambre("CH101", 2);
        ch102 = new Chambre("CH102", 4);
        ch103 = new Chambre("CH103", 2);
        catalogue = List.of(ch101, ch102, ch103);

        Demande sejourC01 = new Demande(
                LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2);
        reservationC01 = reservationService.reserver(ch101, sejourC01, "C01");
    }

    private List<String> numeros(List<Chambre> chambres) {
        return chambres.stream().map(Chambre::getNumero).toList();
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        Demande pour2 = new Demande(
                LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        Demande pour3 = new Demande(
                LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3);

        List<Chambre> resultat2 = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);
        List<Chambre> resultat3 = recherche.rechercher(
                catalogue, pour3, reservationService.getReservations(), dispo);

        assertAll(
                () -> assertNotNull(reservationC01),
                () -> assertEquals(List.of("CH102", "CH103"), numeros(resultat2)),
                () -> assertEquals(List.of("CH102"), numeros(resultat3))
        );
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        Demande pour2 = new Demande(
                LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);

        boolean annulee = reservationService.annuler(
                reservationC01.getId(), "C01", false);
        List<Chambre> resultat = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);

        assertAll(
                () -> assertTrue(annulee),
                () -> assertEquals(
                        List.of("CH101", "CH102", "CH103"), numeros(resultat))
        );
    }
}