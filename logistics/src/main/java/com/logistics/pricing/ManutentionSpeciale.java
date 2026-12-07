package com.logistics.pricing;

public class ManutentionSpeciale extends OptionTarifaire {
    public ManutentionSpeciale(PolitiqueTarifaire delegue) {
        super(delegue);
    }

    @Override
    protected double supplement() {
        return 7;
    }

    @Override
    protected String libelle() {
        return "Manutention speciale";
    }
}