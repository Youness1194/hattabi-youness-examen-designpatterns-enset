package com.logistics.pricing;

public class SuiviRenforce extends OptionTarifaire {
    public SuiviRenforce(PolitiqueTarifaire delegue) {
        super(delegue);
    }

    @Override
    protected double supplement() {
        return 3;
    }

    @Override
    protected String libelle() {
        return "Suivi renforce";
    }
}