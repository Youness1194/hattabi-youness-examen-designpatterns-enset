package com.logistics;

import com.logistics.model.*;
import com.logistics.observer.*;
import com.logistics.pricing.*;
import com.logistics.security.*;

public class Main {
    public static void main(String[] args) {
        Site cas = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rba = new Site("RBA", "Rabat", TypeSite.CENTRE_TRI);
        Site ken = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);

        Expedition exp = new Expedition(new Colis("COL-001", 10));
        exp.abonner(new TableauDeBord());
        exp.abonner(new ServiceInfoClient());

        Troncon t1 = new Troncon(cas, rba, 90);
        t1.ajouterOption(SuiviRenforce::new);
        Troncon t2 = new Troncon(rba, ken, 45, new AdaptateurAncienCalculateur(new AncienCalculateur())); // Adapter
        exp.ajouterTroncon(t1);
        exp.ajouterTroncon(t2);
        System.out.printf("Cout estime: %.2f DH%n", exp.estimerCout());

        t1.setPolitique(new TarifExpress());
        System.out.printf("Apres changement de politique: %.2f DH%n", exp.estimerCout());

        SecurityContext.INSTANCE.login("client1", Role.CLIENT);
        try {
            exp.expedier();
        } catch (SecurityException e) {
            System.out.println("Refuse: " + e.getMessage());
        }

        SecurityContext.INSTANCE.login("agent1", Role.AGENT);
        exp.expedier();
        exp.confirmerLivraison();
    }
}