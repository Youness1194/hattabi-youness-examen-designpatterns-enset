package com.logistics.model;

class EtatLivree implements EtatExpedition {
    @Override
    public String nom() {
        return "LIVREE";
    }
}