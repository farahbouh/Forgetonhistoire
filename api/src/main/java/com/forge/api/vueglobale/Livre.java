package com.forge.api.vueglobale;

import java.util.ArrayList;
import java.util.List;

public class Livre {
    public Integer id;
    public String nom;
    public String type;
    public String description;
    public List<Univers> universliste = new ArrayList<>();

    public Livre() {}

    public Livre(String nom, String type, String description) {
        this.nom = nom;
        this.type = type;
        this.description = description;
    }
}
