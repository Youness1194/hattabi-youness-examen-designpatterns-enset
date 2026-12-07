package com.logistics.model;

import com.logistics.observer.EvenementExpedition;
import com.logistics.observer.ExpeditionObserver;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Expedition {
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private final CopyOnWriteArrayList<ExpeditionObserver> observateurs = new CopyOnWriteArrayList<>();
    private EtatExpedition etat = new EtatPreparation(); // initial state

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public void ajouterTroncon(Troncon t) {
        etat.ajouterTroncon(this, t);
    }

    public void retirerDernierTroncon() {
        etat.retirerDernierTroncon(this);
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    // ----- Observer -----
    public void abonner(ExpeditionObserver o) {
        observateurs.addIfAbsent(o);
    }

    public void desabonner(ExpeditionObserver o) {
        observateurs.remove(o);
    }

    public boolean itineraireValide() {
        if (itineraire.isEmpty())
            return false;
        for (int i = 0; i < itineraire.size() - 1; i++)
            if (!itineraire.get(i).getArrivee().equals(itineraire.get(i + 1).getDepart()))
                return false;
        return true;
    }

    public double estimerCout() {
        if (!itineraireValide())
            throw new IllegalStateException("Itineraire invalide: estimation impossible");
        return itineraire.stream().mapToDouble(t -> t.cout(colis.poidsKg())).sum();
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return List.copyOf(itineraire);
    }

    public String getEtat() {
        return etat.nom();
    }

    void ajouterTronconInterne(Troncon t) {
        itineraire.add(Objects.requireNonNull(t));
    }

    void retirerDernierTronconInterne() {
        if (itineraire.isEmpty())
            throw new IllegalStateException("Itineraire vide");
        itineraire.remove(itineraire.size() - 1);
    }

    void changerEtat(EtatExpedition nouvelEtat) {
        String ancien = etat.nom();
        this.etat = nouvelEtat;
        EvenementExpedition ev = new EvenementExpedition(colis.reference(), ancien, nouvelEtat.nom());
        observateurs.forEach(o -> o.onChangementEtat(ev));
    }
}