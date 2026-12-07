package com.logistics.model;

public record Colis(String reference, double poidsKg) {
    public Colis {
        if (reference == null || reference.isBlank())
            throw new IllegalArgumentException("reference requise");
        if (!(poidsKg > 0))
            throw new IllegalArgumentException("poids strictement positif requis");
    }
}