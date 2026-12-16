
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

class RechercheServiceTest {

    private final RechercheService service = new RechercheService();

    private final DisponibiliteService disponibiliteService =
            new DisponibiliteService();

    @Test
    void seuleLaChambreSansConflitDoitEtreRetournee() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Reservation reservation = new Reservation(
                "R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5),
                LocalDate.of(2027, 6, 10)
        );

        Demande demande = demande();

        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102),
                demande,
                List.of(reservation),
                disponibiliteService
        );

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    void listeDeChambresAbsenteDoitRetournerUneListeVide() {
        List<Chambre> resultat = service.rechercher(
                null, demande(), List.of(), disponibiliteService
        );

        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    @Test
    void aucuneChambreDisponibleDoitRetournerUneListeVide() {
        Chambre ch101 = new Chambre("CH101", 2);

        Reservation reservation = new Reservation(
                "R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5),
                LocalDate.of(2027, 6, 10)
        );

        List<Chambre> resultat = service.rechercher(
                List.of(ch101),
                demande(),
                List.of(reservation),
                disponibiliteService
        );

        assertTrue(resultat.isEmpty());
    }

    @Test
    void listeVideDeChambresDoitRetournerUneListeVide() {
        List<Chambre> resultat = service.rechercher(
                List.of(), demande(), List.of(), disponibiliteService
        );

        assertTrue(resultat.isEmpty());
    }

    @Test
    void chambreAvecCapaciteInsuffisanteNeDoitPasEtreRetournee() {
        Chambre ch101 = new Chambre("CH101", 1);

        List<Chambre> resultat = service.rechercher(
                List.of(ch101), demande(), List.of(), disponibiliteService
        );

        assertTrue(resultat.isEmpty());
    }

    @Test
    void convertirCapaciteValideDoitRetournerQuatre() {
        assertEquals(4, service.convertirCapacite("4"));
    }

    @Test
    void convertirCapaciteInvalideDoitRetournerZero() {
        assertEquals(0, service.convertirCapacite("invalide"));
    }

    @Test
    void disponibiliteServiceNullDoitRetournerUneListeVide() {
        List<Chambre> resultat = service.rechercher(
                List.of(new Chambre("CH101", 2)),
                demande(),
                List.of(),
                null
        );

        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    private Demande demande() {
        return new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );
    }
}
