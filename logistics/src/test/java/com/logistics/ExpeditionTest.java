package com.logistics;

import com.logistics.aspect.LoggingAspect;
import com.logistics.model.*;
import com.logistics.observer.*;
import com.logistics.security.*;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExpeditionTest {
    static final Site CAS = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    static final Site RBA = new Site("RBA", "Rabat", TypeSite.CENTRE_TRI);
    static final Site KEN = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);
    static final Site TNG = new Site("TNG", "Tanger", TypeSite.CENTRE_TRI);

    @BeforeEach
    void login() {
        SecurityContext.INSTANCE.login("agent", Role.AGENT);
    }

    @AfterEach
    void logout() {
        SecurityContext.INSTANCE.logout();
    }

    private Expedition figure1() {
        Expedition e = new Expedition(new Colis("C1", 10));
        e.ajouterTroncon(new Troncon(CAS, RBA, 90));
        e.ajouterTroncon(new Troncon(RBA, KEN, 45));
        return e;
    }

    @Test
    void startsInPreparation() {
        assertEquals("PREPARATION", figure1().getEtat());
    }

    @Test
    void costIsSumOfTroncons() {
        assertEquals(50.8, figure1().estimerCout(), 1e-9);
    }

    @Test
    void brokenChainIsInvalid() {
        Expedition e = new Expedition(new Colis("C2", 5));
        e.ajouterTroncon(new Troncon(CAS, RBA, 90));
        e.ajouterTroncon(new Troncon(KEN, TNG, 40));
        assertFalse(e.itineraireValide());
        assertThrows(IllegalStateException.class, e::estimerCout);
    }

    @Test
    void emptyItineraryCannotBeEstimatedOrShipped() {
        Expedition e = new Expedition(new Colis("C3", 5));
        assertThrows(IllegalStateException.class, e::estimerCout);
        assertThrows(IllegalStateException.class, e::expedier);
        assertEquals("PREPARATION", e.getEtat());
    }

    @Test
    void fullLifecycle() {
        Expedition e = figure1();
        e.expedier();
        assertEquals("EN_TRANSIT", e.getEtat());
        e.confirmerLivraison();
        assertEquals("LIVREE", e.getEtat());
    }

    @Test
    void confirmInPreparationIsRefusedAndStateUnchanged() {
        Expedition e = figure1();
        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertEquals("PREPARATION", e.getEtat());
    }

    @Test
    void itineraryFrozenAfterShipping() {
        Expedition e = figure1();
        e.expedier();
        assertThrows(IllegalStateException.class, () -> e.ajouterTroncon(new Troncon(KEN, TNG, 10)));
        assertThrows(IllegalStateException.class, e::retirerDernierTroncon);
        assertEquals(2, e.getItineraire().size());
    }

    @Test
    void deliveredIsTerminal() {
        Expedition e = figure1();
        e.expedier();
        e.confirmerLivraison();
        assertThrows(IllegalStateException.class, e::expedier);
        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertEquals("LIVREE", e.getEtat());
    }

    @Test
    void subscribersAreNotifiedOnSuccessfulTransitionsOnly() {
        Expedition e = figure1();
        List<EvenementExpedition> recus = new ArrayList<>();
        e.abonner(recus::add);

        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertTrue(recus.isEmpty());

        e.expedier();
        e.confirmerLivraison();
        assertEquals(2, recus.size());
        assertEquals("PREPARATION", recus.get(0).ancienEtat());
        assertEquals("EN_TRANSIT", recus.get(0).nouvelEtat());
    }

    @Test
    void unsubscribeStopsNotifications() {
        Expedition e = figure1();
        List<EvenementExpedition> recus = new ArrayList<>();
        ExpeditionObserver obs = recus::add;
        e.abonner(obs);
        e.desabonner(obs);
        e.expedier();
        assertTrue(recus.isEmpty());
    }

    @Test
    void clientCannotShipAndNothingChanges() {
        SecurityContext.INSTANCE.login("client", Role.CLIENT);
        Expedition e = figure1();
        List<EvenementExpedition> recus = new ArrayList<>();
        e.abonner(recus::add);

        assertThrows(SecurityException.class, e::expedier);
        assertEquals("PREPARATION", e.getEtat());
        assertTrue(recus.isEmpty());
    }

    @Test
    void anonymousCannotConfirmDelivery() {
        Expedition e = figure1();
        e.expedier();
        SecurityContext.INSTANCE.logout();
        assertThrows(SecurityException.class, e::confirmerLivraison);
        assertEquals("EN_TRANSIT", e.getEtat());
    }

    @Test
    void callsAreJournalised() {
        LoggingAspect.JOURNAL.clear();
        Expedition e = figure1();
        e.expedier();
        assertThrows(IllegalStateException.class, e::expedier); // second call refused
        assertTrue(LoggingAspect.JOURNAL.contains("Expedition.expedier -> SUCCES"));
        assertTrue(LoggingAspect.JOURNAL.stream()
                .anyMatch(l -> l.startsWith("Expedition.expedier -> EXCEPTION IllegalStateException")));
    }
}