package com.logistics.pricing;

public class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculer(double p, double d) {
        return 10 + 0.12 * d + 2 * p;
    }

    @Override
    public String nom() {
        return "Express";
    }
}