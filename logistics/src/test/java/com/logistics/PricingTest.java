package com.logistics;

import com.logistics.model.*;
import com.logistics.pricing.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PricingTest {
    @Test
    void standardTariff() {
        assertEquals(27.2, new TarifStandard().calculer(10, 90), 1e-9);
    }

    @Test
    void expressTariff() {
        assertEquals(40.8, new TarifExpress().calculer(10, 90), 1e-9);
    }

    @Test
    void adapterRoundsGramsAndConvertsToDh() {
        int[] seen = new int[1];
        PolitiqueTarifaire p = new AdaptateurAncienCalculateur((g, km) -> {
            seen[0] = g;
            return 3210;
        });
        assertEquals(32.10, p.calculer(1.2346, 90), 1e-9);
        assertEquals(1235, seen[0]); // 1234.6 g -> 1235 g
    }

    @Test
    void optionsAreCumulative() {
        Troncon t = new Troncon(new Site("A", "A", TypeSite.DEPOT), new Site("B", "B", TypeSite.DEPOT), 90);
        t.ajouterOption(SuiviRenforce::new);
        t.ajouterOption(ManutentionSpeciale::new);
        assertEquals(27.2 + 3 + 7, t.cout(10), 1e-9);
    }

    @Test
    void replacingPolicyKeepsOptions() {
        Troncon t = new Troncon(new Site("A", "A", TypeSite.DEPOT), new Site("B", "B", TypeSite.DEPOT), 90);
        t.ajouterOption(SuiviRenforce::new);
        t.setPolitique(new TarifExpress());
        assertEquals(40.8 + 3, t.cout(10), 1e-9);
    }

    @Test
    void invalidValuesAreRejected() {
        Site a = new Site("A", "A", TypeSite.DEPOT);
        assertThrows(IllegalArgumentException.class, () -> new Troncon(a, a, 0));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C", 0));
    }
}