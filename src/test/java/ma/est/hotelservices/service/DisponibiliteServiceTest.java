
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

class DisponibiliteServiceTest {

    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    // Test des capacités invalides
    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    // Test des dates invalides
    @ParameterizedTest
    @CsvSource({
        "10, 10",
        "12, 10"
    })
    void datesInvalidesDoiventEtreRefusees(int arrivee, int depart) {
        Demande demande = demande(arrivee, depart, 2);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    // Test des bornes avec une réservation existante
    @ParameterizedTest
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    void bornesDeReservationDoiventEtreRespectees(
            int arrivee, int depart, boolean attendu) {

        Reservation reservation = reservation(5, 10);
        Demande demande = demande(arrivee, depart, 2);

        assertTrue(
            service.disponible(chambre, demande, List.of(reservation))
                == attendu
        );
    }

    // Test d'une liste de réservations nulle
    @Test
    void reservationsNullesDoiventRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(
            LocalDate.of(2027, 6, jourArrivee),
            LocalDate.of(2027, 6, jourDepart),
            personnes
        );
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation(
            "R01",
            "C01",
            "CH101",
            LocalDate.of(2027, 6, jourArrivee),
            LocalDate.of(2027, 6, jourDepart)
        );
    }
}
