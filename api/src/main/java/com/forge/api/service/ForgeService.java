package com.forge.api.service;

import com.google.gson.Gson;
import com.forge.api.elements.*;
import com.forge.api.temporalite.*;
import com.forge.api.vueglobale.*;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ForgeService {

    private final Gson gson = new Gson();
    private final Path fichier = Paths.get("bibliotheque.json");
    private Bibliotheque biblio = new Bibliotheque(1, "Ma Bibliotheque", "Principale");

    public ForgeService() {
        charger();
        seedSiVide();
    }

    public Gson getGson() { return gson; }
    public Bibliotheque getBiblio() { return biblio; }

    public void sauvegarder() {
        try {
            Files.writeString(fichier, gson.toJson(biblio));
        } catch (Exception e) {
            System.out.println("Erreur sauvegarde : " + e.getMessage());
        }
    }

    private void charger() {
        if (!Files.exists(fichier)) return;
        try {
            Bibliotheque chargee = gson.fromJson(Files.readString(fichier), Bibliotheque.class);
            if (chargee != null) biblio = chargee;
            System.out.println(biblio.livreliste.size() + " livre(s) charge(s)");
        } catch (Exception e) {
            System.out.println("Erreur lecture : " + e.getMessage());
        }
    }

    private void seedSiVide() {
        if (!biblio.livreliste.isEmpty()) return;
        Livre l1 = new Livre("Le Seigneur des Anneaux", "Fantastique", "Une quete epique");
        l1.id = 1;
        Univers u1 = new Univers(1, "Terre du Milieu");
        u1.ajoutepersonnage(new Personnage(1, "Baggins", "Frodon", "Porteur de l'Anneau"));
        u1.ajoutepersonnage(new Personnage(2, "Le Gris", "Gandalf", "Magicien Istari"));
        l1.universliste.add(u1);

        Livre l2 = new Livre("Star Wars", "Science-Fiction", "Une galaxie lointaine");
        l2.id = 2;
        Univers u2 = new Univers(2, "Galaxie lointaine");
        u2.ajoutepersonnage(new Personnage(3, "Skywalker", "Luke", "Jedi"));
        u2.ajoutepersonnage(new Personnage(4, "Organa", "Leia", "Princesse rebelle"));
        l2.universliste.add(u2);

        biblio.ajoutelivre(l1);
        biblio.ajoutelivre(l2);
        sauvegarder();
        System.out.println("Donnees de test injectees (2 livres)");
    }

    public Livre trouverLivre(int id) {
        for (Livre l : biblio.livreliste) if (l.id != null && l.id == id) return l;
        return null;
    }

    public Univers trouverUnivers(int id) {
        for (Livre l : biblio.livreliste)
            for (Univers u : l.universliste)
                if (u.id == id) return u;
        return null;
    }

    public Personnage trouverPersonnage(Univers u, int id) {
        for (Personnage p : u.listePersonnages) if (p.id == id) return p;
        return null;
    }

    public Lieux trouverLieu(Univers u, int id) {
        for (Lieux l : u.listeLieux) if (l.id == id) return l;
        return null;
    }

    public Evenement trouverEvenement(Univers u, int id) {
        for (Evenement e : u.listeEvenements) if (e.id == id) return e;
        return null;
    }

    public int prochainIdLivre() {
        int max = 0;
        for (Livre l : biblio.livreliste) if (l.id != null && l.id > max) max = l.id;
        return max + 1;
    }

    public int prochainIdUnivers() {
        int max = 0;
        for (Livre l : biblio.livreliste)
            for (Univers u : l.universliste) if (u.id > max) max = u.id;
        return max + 1;
    }

    public int prochainIdPersonnage() {
        int max = 0;
        for (Livre l : biblio.livreliste)
            for (Univers u : l.universliste)
                for (Personnage p : u.listePersonnages) if (p.id > max) max = p.id;
        return max + 1;
    }

    public int prochainIdLieu() {
        int max = 0;
        for (Livre l : biblio.livreliste)
            for (Univers u : l.universliste)
                for (Lieux lieu : u.listeLieux) if (lieu.id > max) max = lieu.id;
        return max + 1;
    }

    public int prochainIdEvenement() {
        int max = 0;
        for (Livre l : biblio.livreliste)
            for (Univers u : l.universliste)
                for (Evenement e : u.listeEvenements) if (e.id > max) max = e.id;
        return max + 1;
    }
}
