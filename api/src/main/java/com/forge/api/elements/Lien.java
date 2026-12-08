package com.forge.api.elements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lien {
    public static final int MAX_TYPES = 5;

    public ArrayList<Personnage> perstab = new ArrayList<>();
    public ArrayList<Lieux> lieuxtab = new ArrayList<>();
    public ArrayList<Evenement> evetab = new ArrayList<>();

    public Map<Integer, List<String>> typesPers = new HashMap<>();
    public Map<Integer, List<String>> typesLieux = new HashMap<>();
    public Map<Integer, List<String>> typesEves = new HashMap<>();

    Lien() {}

    public ArrayList<Personnage> recuperepers() { return perstab; }
    public ArrayList<Lieux> recuperelieux() { return lieuxtab; }
    public ArrayList<Evenement> recupereeve() { return evetab; }

    public void creelien(Object t) { creelien(t, ""); }

    /** Renvoie un code : "ok", "deja_type", "max_types" */
    public String creelien(Object t, String type) {
        String typ = type == null ? "" : type.trim();
        if (t instanceof Personnage p) {
            if (!perstab.contains(p)) perstab.add(p);
            if (!typ.isEmpty()) return ajouterType(typesPers, p.id, typ);
        } else if (t instanceof Evenement e) {
            if (!evetab.contains(e)) evetab.add(e);
            if (!typ.isEmpty()) return ajouterType(typesEves, e.id, typ);
        } else if (t instanceof Lieux l) {
            if (!lieuxtab.contains(l)) lieuxtab.add(l);
            if (!typ.isEmpty()) return ajouterType(typesLieux, l.id, typ);
        }
        return "ok";
    }

    private String ajouterType(Map<Integer, List<String>> map, int id, String typ) {
        List<String> types = map.computeIfAbsent(id, k -> new ArrayList<>());
        if (types.contains(typ)) return "deja_type";
        if (types.size() >= MAX_TYPES) return "max_types";
        types.add(typ);
        return "ok";
    }

    public List<String> getTypes(Object t) {
        Map<Integer, List<String>> map = null;
        int id = -1;
        if (t instanceof Personnage p) { map = typesPers; id = p.id; }
        else if (t instanceof Lieux l) { map = typesLieux; id = l.id; }
        else if (t instanceof Evenement e) { map = typesEves; id = e.id; }
        if (map == null) return List.of();
        return map.getOrDefault(id, List.of());
    }

    public void supprimer(Object t) {
        if (t instanceof Personnage p) { perstab.remove(p); typesPers.remove(p.id); }
        else if (t instanceof Lieux l) { lieuxtab.remove(l); typesLieux.remove(l.id); }
        else if (t instanceof Evenement e) { evetab.remove(e); typesEves.remove(e.id); }
    }

    public boolean estdedans(Object t) {
        if (t instanceof Personnage) return perstab.contains(t);
        if (t instanceof Lieux) return lieuxtab.contains(t);
        if (t instanceof Evenement) return evetab.contains(t);
        return false;
    }
}
