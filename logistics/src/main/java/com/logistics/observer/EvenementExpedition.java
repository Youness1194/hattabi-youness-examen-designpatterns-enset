package com.logistics.observer;

public record EvenementExpedition(String reference, String ancienEtat, String nouvelEtat) {
    @Override
    public String toString() {
        return "Expedition " + reference + " : " + ancienEtat + " -> " + nouvelEtat;
    }
}