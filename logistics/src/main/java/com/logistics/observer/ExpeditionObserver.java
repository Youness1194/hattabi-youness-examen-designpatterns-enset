package com.logistics.observer;

@FunctionalInterface
public interface ExpeditionObserver {
    void onChangementEtat(EvenementExpedition ev);
}