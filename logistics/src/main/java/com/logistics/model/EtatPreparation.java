package com.logistics.model;

class EtatPreparation implements EtatExpedition {
    @Override
    public void ajouterTroncon(Expedition e, Troncon t) {
        e.ajouterTronconInterne(t);
    }

    @Override
    public void retirerDernierTroncon(Expedition e) {
        e.retirerDernierTronconInterne();
    }

    @Override
    public void expedier(Expedition e) {
        if (!e.itineraireValide())
            throw new IllegalStateException("Itineraire invalide: expedition impossible");
        e.changerEtat(new EtatEnTransit());
    }

    @Override
    public String nom() {
        return "PREPARATION";
    }
}