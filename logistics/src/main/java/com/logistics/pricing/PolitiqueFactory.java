package com.logistics.pricing;

public final class PolitiqueFactory {
    private PolitiqueFactory() {
    }

    public static PolitiqueTarifaire create(String type) {
        return switch (type.toLowerCase()) {
            case "standard" -> new TarifStandard();
            case "express" -> new TarifExpress();
            case "ancien" -> new AdaptateurAncienCalculateur(new AncienCalculateur());
            default -> throw new IllegalArgumentException("Politique inconnue: " + type);
        };
    }
}