package com.logistics.security;

public enum SecurityContext {
    INSTANCE;

    private String utilisateur;
    private Role role;

    public void login(String utilisateur, Role role) {
        this.utilisateur = utilisateur;
        this.role = role;
    }

    public void logout() {
        this.utilisateur = null;
        this.role = null;
    }

    public boolean aLeRole(Role r) {
        return role == r;
    }

    public String utilisateur() {
        return utilisateur;
    }
}