package com.logistics.model;

public interface EtatExpedition {
    String nom();

    default void ajouterTroncon(Expedition e, Troncon t) {
        throw refus("modifier l'itineraire");
    }

    default void retirerDernierTroncon(Expedition e) {
        throw refus("modifier l'itineraire");
    }

    default void expedier(Expedition e) {
        throw refus("expedier");
    }

    default void confirmerLivraison(Expedition e) {
        throw refus("confirmer la livraison");
    }

    private IllegalStateException refus(String operation) {
        return new IllegalStateException("Operation refusee (" + operation + ") a l'etat " + nom());
    }
}