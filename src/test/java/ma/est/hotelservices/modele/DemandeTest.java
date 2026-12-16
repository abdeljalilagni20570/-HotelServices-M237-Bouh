
package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    void datesCorrectesDoiventEtreValides() {
        Demande demande = new Demande(
            LocalDate.of(2027, 6, 8),
            LocalDate.of(2027, 6, 12),
            2
        );

        assertTrue(demande.datesValides());
    }

    @Test
    void datesIdentiquesDoiventEtreInvalides() {
        LocalDate date = LocalDate.of(2027, 6, 8);

        Demande demande = new Demande(date, date, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeApresDepartDoitEtreInvalide() {
        Demande demande = new Demande(
            LocalDate.of(2027, 6, 15),
            LocalDate.of(2027, 6, 10),
            2
        );

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeNulleDoitEtreInvalide() {
        Demande demande = new Demande(
            null,
            LocalDate.of(2027, 6, 12),
            2
        );

        assertFalse(demande.datesValides());
    }

    @Test
    void departNulDoitEtreInvalide() {
        Demande demande = new Demande(
            LocalDate.of(2027, 6, 8),
            null,
            2
        );

        assertFalse(demande.datesValides());
    }

    @Test
    void gettersDoiventRetournerLesInformationsCorrectes() {
        LocalDate arrivee = LocalDate.of(2027, 6, 8);
        LocalDate depart = LocalDate.of(2027, 6, 12);

        Demande demande = new Demande(arrivee, depart, 2);

        assertEquals(arrivee, demande.getArrivee());
        assertEquals(depart, demande.getDepart());
        assertEquals(2, demande.getNombrePersonnes());
    }
}
