package com.logistics.pricing;

public interface PolitiqueTarifaire {
    double calculer(double poidsKg, double distanceKm);

    String nom();
}