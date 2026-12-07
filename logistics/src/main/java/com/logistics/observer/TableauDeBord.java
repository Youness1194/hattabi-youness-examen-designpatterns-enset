package com.logistics.observer;

import java.util.*;

public class TableauDeBord implements ExpeditionObserver {
    private final List<String> historique = new ArrayList<>();

    @Override
    public void onChangementEtat(EvenementExpedition ev) {
        historique.add(ev.toString());
        System.out.println("[Dashboard] " + ev);
    }

    public List<String> getHistorique() {
        return List.copyOf(historique);
    }
}