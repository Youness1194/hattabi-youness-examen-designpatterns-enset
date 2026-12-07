package com.logistics.model;

import java.util.Objects;

public record Site(String code, String nom, TypeSite type) {
    public Site {
        if (code == null || code.isBlank())
            throw new IllegalArgumentException("code requis");
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("nom requis");
        Objects.requireNonNull(type, "type requis");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Site s && s.code.equals(code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return nom;
    }
}