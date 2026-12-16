
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import ma.est.hotelservices.modele.Notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    void listeDoitEtreVideAuDepart() {
        assertTrue(service.getNotifications().isEmpty());
    }

    @Test
    void simulerDoitAjouterUneNotification() {
        service.simuler("C01", "Réservation confirmée");

        assertEquals(1, service.getNotifications().size());
    }

    @Test
    void plusieursNotificationsDoiventEtreConservees() {
        service.simuler("C01", "Réservation confirmée");
        service.simuler("C02", "Réservation annulée");

        assertEquals(2, service.getNotifications().size());
    }

    @Test
    void listeRetourneeNeDoitPasEtreModifiable() {
        service.simuler("C01", "Réservation confirmée");

        List<Notification> notifications = service.getNotifications();

        assertThrows(
            UnsupportedOperationException.class,
            () -> notifications.clear()
        );
    }
}
