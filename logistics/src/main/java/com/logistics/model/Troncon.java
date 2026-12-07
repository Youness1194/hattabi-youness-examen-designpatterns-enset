package com.logistics.model;

import com.logistics.pricing.PolitiqueTarifaire;
import com.logistics.pricing.TarifStandard;
import java.util.*;
import java.util.function.UnaryOperator;

public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique; // Strategy
    private final List<UnaryOperator<PolitiqueTarifaire>> options = new ArrayList<>(); // Decorators

    public Troncon(Site depart, Site arrivee, double distanceKm) {
        this(depart, arrivee, distanceKm, new TarifStandard());
    }

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (!(distanceKm > 0))
            throw new IllegalArgumentException("distance strictement positive requise");
        this.distanceKm = distanceKm;
        this.politique = Objects.requireNonNull(politique);
    }

    public void setPolitique(PolitiqueTarifaire p) {
        this.politique = Objects.requireNonNull(p);
    }

    public void ajouterOption(UnaryOperator<PolitiqueTarifaire> option) {
        options.add(Objects.requireNonNull(option));
    }

    public PolitiqueTarifaire politiqueEffective() {
        PolitiqueTarifaire p = politique;
        for (UnaryOperator<PolitiqueTarifaire> opt : options)
            p = opt.apply(p);
        return p;
    }

    public double cout(double poidsKg) {
        return politiqueEffective().calculer(poidsKg, distanceKm);
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    @Override
    public String toString() {
        return depart + " -> " + arrivee + " (" + distanceKm + " km) [" + politiqueEffective().nom() + "]";
    }
}