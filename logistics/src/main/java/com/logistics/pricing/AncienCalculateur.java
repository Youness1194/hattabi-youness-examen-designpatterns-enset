package com.logistics.pricing;

public class AncienCalculateur implements CalculateurLegacy {
    @Override
    public int prixCentimes(int poidsGrammes, double distanceKm) {
        return (int) Math.round(400 + 9 * distanceKm + 0.2 * poidsGrammes);
    }
}