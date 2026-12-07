package com.logistics.pricing;

import java.util.Objects;

public class AdaptateurAncienCalculateur implements PolitiqueTarifaire {
    private final CalculateurLegacy legacy;

    public AdaptateurAncienCalculateur(CalculateurLegacy legacy) {
        this.legacy = Objects.requireNonNull(legacy);
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        int grammes = (int) Math.round(poidsKg * 1000);
        return legacy.prixCentimes(grammes, distanceKm) / 100.0;
    }

    @Override
    public String nom() {
        return "Ancien calculateur";
    }
}