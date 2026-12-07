package com.logistics.pricing;

import java.util.Objects;

public abstract class OptionTarifaire implements PolitiqueTarifaire {
    protected final PolitiqueTarifaire delegue;

    protected OptionTarifaire(PolitiqueTarifaire delegue) {
        this.delegue = Objects.requireNonNull(delegue);
    }

    protected abstract double supplement();

    protected abstract String libelle();

    @Override
    public double calculer(double p, double d) {
        return delegue.calculer(p, d) + supplement();
    }

    @Override
    public String nom() {
        return delegue.nom() + " + " + libelle();
    }
}