package com.logistics.pricing;

public class TarifStandard implements PolitiqueTarifaire {
    @Override
    public double calculer(double p, double d) {
        return 5 + 0.08 * d + 1.50 * p;
    }

    @Override
    public String nom() {
        return "Standard";
    }
}