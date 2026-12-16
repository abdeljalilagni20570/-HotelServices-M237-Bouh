package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService reservationService;
    private Chambre ch101;
    private Demande demande;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
        ch101 = new Chambre("CH101", 2);
        demande = new Demande(
                LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2);
    }

    @Test
    void reservationReussie_declencheUneNotification() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);

        Reservation r = reservationService.reserver(ch101, demande, "C01");

        assertNotNull(r);
        verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
    }

    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(false);

        Reservation r = reservationService.reserver(ch101, demande, "C01");

        assertNull(r);
        assertTrue(reservationService.getReservations().isEmpty());
        verify(mockNotif, never()).simuler(anyString(), anyString());
    }

    @Test
    void annulationReussie_declencheNotificationAnnulation() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);
        Reservation r = reservationService.reserver(ch101, demande, "C01");
        String idReservation = r.getId();

        boolean annulee = reservationService.annuler(idReservation, "C01", false);

        assertTrue(annulee);
        verify(mockNotif, times(2)).simuler(eq("C01"), anyString());
        verify(mockNotif, times(1)).simuler(eq("C01"), contains("annulée"));
    }
}