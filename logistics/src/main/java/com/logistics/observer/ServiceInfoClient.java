package com.logistics.observer;

public class ServiceInfoClient implements ExpeditionObserver {
    @Override
    public void onChangementEtat(EvenementExpedition ev) {
        System.out.println("[Client] Votre colis " + ev.reference() + " est maintenant : " + ev.nouvelEtat());
    }
}