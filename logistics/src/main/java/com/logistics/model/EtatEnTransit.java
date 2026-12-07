package com.logistics.model;

class EtatEnTransit implements EtatExpedition {
    @Override
    public void confirmerLivraison(Expedition e) {
        e.changerEtat(new EtatLivree());
    }

    @Override
    public String nom() {
        return "EN_TRANSIT";
    }
}