package com.forge.api.api;

import com.forge.api.elements.*;
import com.forge.api.service.ForgeService;
import com.forge.api.temporalite.Calendrier;
import com.forge.api.temporalite.Date;
import com.forge.api.vueglobale.*;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
public class ForgeApiController {

    private final ForgeService service;
    private final Gson gson;

    public ForgeApiController(ForgeService service) {
        this.service = service;
        this.gson = service.getGson();
    }

    @GetMapping("/test")
    public String test() {
        return "Bravo, la connexion Java Spring Angular fonctionne !";
    }

    @GetMapping("/api/livres")
    public String listerLivres() {
        return gson.toJson(service.getBiblio().livreliste);
    }

    @PostMapping("/api/livres")
    public String creerLivre(@RequestBody String body) {
        LivreEntrant e = gson.fromJson(body, LivreEntrant.class);
        Livre nouveau = new Livre(
            e.nom != null ? e.nom : "Sans nom",
            e.type != null ? e.type : "",
            e.description != null ? e.description : ""
        );
        nouveau.id = service.prochainIdLivre();
        service.getBiblio().ajoutelivre(nouveau);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", nouveau.id));
    }

    @GetMapping("/api/univers")
    public String listerUnivers(@RequestParam int livreId) {
        Livre livre = service.trouverLivre(livreId);
        if (livre == null) return gson.toJson(new Erreur("Livre introuvable"));
        return gson.toJson(livre.universliste);
    }

    @PostMapping("/api/univers")
    public String creerUnivers(@RequestParam int livreId, @RequestBody String body) {
        Livre livre = service.trouverLivre(livreId);
        if (livre == null) return gson.toJson(new Erreur("Livre introuvable"));
        UniversEntrant e = gson.fromJson(body, UniversEntrant.class);
        Univers nouveau = new Univers(service.prochainIdUnivers(), e.nom);
        nouveau.type = e.type != null ? e.type : "";
        livre.universliste.add(nouveau);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", nouveau.id));
    }

    @DeleteMapping("/api/univers")
    public String supprimerUnivers(@RequestParam int livreId, @RequestParam int id) {
        Livre livre = service.trouverLivre(livreId);
        if (livre == null) return gson.toJson(new Erreur("Livre introuvable"));
        Univers cible = service.trouverUnivers(id);
        if (cible == null) return gson.toJson(new Erreur("Univers introuvable"));
        livre.universliste.remove(cible);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", id));
    }

    @GetMapping("/api/personnages")
    public String listerPersonnages(@RequestParam int universId) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        return gson.toJson(u.listePersonnages);
    }

    @PostMapping("/api/personnages")
    public String creerPersonnage(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        PersonnageEntrant e = gson.fromJson(body, PersonnageEntrant.class);
        Personnage p = new Personnage(service.prochainIdPersonnage(),
            e.nom != null ? e.nom : "",
            e.prenom != null ? e.prenom : "",
            e.description != null ? e.description : "");
        appliquerDates(p, e);
        if (!datesCoherentes(p)) return gson.toJson(new Erreur("Incoherence : deces avant naissance"));
        u.listePersonnages.add(p);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", p.id));
    }

    @PutMapping("/api/personnages")
    public String modifierPersonnage(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        PersonnageEntrant e = gson.fromJson(body, PersonnageEntrant.class);
        if (e.id == null) return gson.toJson(new Erreur("ID manquant"));
        Personnage p = service.trouverPersonnage(u, e.id);
        if (p == null) return gson.toJson(new Erreur("Personnage introuvable"));
        if (e.nom != null) p.nom = e.nom;
        if (e.prenom != null) p.prenom = e.prenom;
        if (e.description != null) p.description = e.description;
        appliquerDates(p, e);
        if (!datesCoherentes(p)) return gson.toJson(new Erreur("Incoherence : deces avant naissance"));
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", p.id));
    }

    @DeleteMapping("/api/personnages")
    public String supprimerPersonnage(@RequestParam int universId, @RequestParam int id) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        Personnage p = service.trouverPersonnage(u, id);
        if (p == null) return gson.toJson(new Erreur("Personnage introuvable"));
        u.listePersonnages.remove(p);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", id));
    }

    @GetMapping("/api/lieux")
    public String listerLieux(@RequestParam int universId) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        return gson.toJson(u.listeLieux);
    }

    @PostMapping("/api/lieux")
    public String creerLieu(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        LieuEntrant e = gson.fromJson(body, LieuEntrant.class);
        Lieux nouveau = new Lieux(service.prochainIdLieu(), e.nom, e.type);
        u.listeLieux.add(nouveau);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", nouveau.id));
    }

    @PutMapping("/api/lieux")
    public String modifierLieu(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        LieuEntrant e = gson.fromJson(body, LieuEntrant.class);
        if (e.id == null) return gson.toJson(new Erreur("ID manquant"));
        Lieux cible = service.trouverLieu(u, e.id);
        if (cible == null) return gson.toJson(new Erreur("Lieu introuvable"));
        if (e.nom != null && !e.nom.isBlank()) cible.nom.add(e.nom);
        if (e.type != null && !e.type.isBlank()) cible.type.add(e.type);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", cible.id));
    }

    @GetMapping("/api/evenements")
    public String listerEvenements(@RequestParam int universId) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        return gson.toJson(u.listeEvenements);
    }

    @PostMapping("/api/evenements")
    public String creerEvenement(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        EvenementEntrant e = gson.fromJson(body, EvenementEntrant.class);
        Evenement nouveau = new Evenement(service.prochainIdEvenement(),
            e.titre != null ? e.titre : "",
            e.description != null ? e.description : "");
        if (e.jour != null && e.mois != null && e.annee != null)
            nouveau.dateDebut = new Date(e.annee, e.mois, e.jour);
        u.listeEvenements.add(nouveau);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", nouveau.id));
    }

    @PutMapping("/api/evenements")
    public String modifierEvenement(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        EvenementEntrant e = gson.fromJson(body, EvenementEntrant.class);
        if (e.id == null) return gson.toJson(new Erreur("ID manquant"));
        Evenement cible = service.trouverEvenement(u, e.id);
        if (cible == null) return gson.toJson(new Erreur("Evenement introuvable"));
        if (e.titre != null) cible.titre = e.titre;
        if (e.description != null) cible.description = e.description;
        if (e.jour != null && e.mois != null && e.annee != null)
            cible.dateDebut = new Date(e.annee, e.mois, e.jour);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", cible.id));
    }

    @GetMapping("/api/calendrier")
    public String listerCalendrier(@RequestParam int universId) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        if (u.calendrier == null) return gson.toJson(new Erreur("Calendrier non initialise"));
        return gson.toJson(u.calendrier);
    }

    @PostMapping("/api/calendrier")
    public String ajouterDateCalendrier(@RequestParam int universId, @RequestBody String body) {
        Univers u = service.trouverUnivers(universId);
        if (u == null) return gson.toJson(new Erreur("Univers introuvable"));
        CalendrierEntrant e = gson.fromJson(body, CalendrierEntrant.class);
        if (e.jour == null || e.mois == null || e.annee == null)
            return gson.toJson(new Erreur("Jour, mois, annee obligatoires"));
        Date nouvelle = new Date(e.annee, e.mois, e.jour);
        if (u.calendrier == null)
            u.calendrier = new Calendrier(new Date(9999, 12, 31), new Date(-9999, 1, 1));
        int avant = u.calendrier.grille.size();
        u.calendrier.ajouterDate(nouvelle);
        int apres = u.calendrier.grille.size();
        if (apres == avant) return gson.toJson(new Erreur("Date invalide ou deja presente"));
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", 0));
    }

    private void appliquerDates(Personnage p, PersonnageEntrant e) {
        if (e.jour != null && e.mois != null && e.annee != null)
            p.dateNaissance = new Date(e.annee, e.mois, e.jour);
        if (e.jourDeces != null && e.moisDeces != null && e.anneeDeces != null)
            p.dateDeces = new Date(e.anneeDeces, e.moisDeces, e.jourDeces);
    }

    private boolean datesCoherentes(Personnage p) {
        if (p.dateNaissance == null || p.dateDeces == null) return true;
        return p.estcequevivant(p.dateNaissance);
    }

    static class LivreEntrant { String nom; String type; String description; }
    static class UniversEntrant { String nom; String type; }
    static class PersonnageEntrant {
        Integer id; String nom; String prenom; String description;
        Integer jour, mois, annee, jourDeces, moisDeces, anneeDeces;
    }
    static class LieuEntrant { Integer id; String nom; String type; }
    static class EvenementEntrant { Integer id; String titre; String description; Integer jour, mois, annee; }
    static class CalendrierEntrant { Integer jour, mois, annee; }
    static class ReponseId { String statut; int id; ReponseId(String s, int i) { statut = s; id = i; } }
    static class Erreur { String erreur; Erreur(String e) { erreur = e; } }
    
    @GetMapping("/api/liens")
    public String listerLiens(@RequestParam String sourceType, @RequestParam int sourceId) {
        Object source = trouverEntite(sourceType, sourceId);
        if (source == null) return gson.toJson(new Erreur("Entité source introuvable"));
        Lien lien = getLien(source);
        if (lien == null) return gson.toJson(new Erreur("Pas de lien"));
        
        List<LienDto> resultat = new ArrayList<>();
        for (Personnage p : lien.perstab)
            resultat.add(new LienDto("PERSONNAGE", p.id, p.prenom + " " + p.nom, lien.getTypes(p)));
        for (Lieux l : lien.lieuxtab)
            resultat.add(new LienDto("LIEUX", l.id, l.nom.isEmpty() ? "?" : l.nom.get(0), lien.getTypes(l)));
        for (Evenement e : lien.evetab)
            resultat.add(new LienDto("EVENEMENT", e.id, e.titre, lien.getTypes(e)));
        return gson.toJson(resultat);
    }

    @PostMapping("/api/liens")
    public String creerLien(@RequestBody String body) {
        LienEntrant e = gson.fromJson(body, LienEntrant.class);
        Object source = trouverEntite(e.sourceType, e.sourceId);
        Object cible  = trouverEntite(e.cibleType,  e.cibleId);
        if (source == null) return gson.toJson(new Erreur("Source introuvable"));
        if (cible == null)  return gson.toJson(new Erreur("Cible introuvable"));
        
        Lien lien = getLien(source);
        String resultat = lien.creelien(cible, e.type);
        if ("deja_type".equals(resultat)) return gson.toJson(new Erreur("Ce type existe déjà pour cette cible"));
        if ("max_types".equals(resultat)) return gson.toJson(new Erreur("Maximum 5 types atteint pour cette cible"));
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", 0));
    }

    @DeleteMapping("/api/liens")
    public String supprimerLien(@RequestParam String sourceType, @RequestParam int sourceId,
                                @RequestParam String cibleType, @RequestParam int cibleId) {
        Object source = trouverEntite(sourceType, sourceId);
        Object cible  = trouverEntite(cibleType,  cibleId);
        if (source == null || cible == null) return gson.toJson(new Erreur("Entité introuvable"));
        
        Lien lien = getLien(source);
        lien.supprimer(cible);
        service.sauvegarder();
        return gson.toJson(new ReponseId("ok", 0));
    }

    // Helpers privés
    private Object trouverEntite(String type, int id) {
        switch (type) {
            case "PERSONNAGE": 
                for (Livre l : service.getBiblio().livreliste)
                    for (Univers u : l.universliste)
                        for (Personnage p : u.listePersonnages) if (p.id == id) return p;
                return null;
            case "LIEUX":
                for (Livre l : service.getBiblio().livreliste)
                    for (Univers u : l.universliste)
                        for (Lieux lx : u.listeLieux) if (lx.id == id) return lx;
                return null;
            case "EVENEMENT":
                for (Livre l : service.getBiblio().livreliste)
                    for (Univers u : l.universliste)
                        for (Evenement ev : u.listeEvenements) if (ev.id == id) return ev;
                return null;
        }
        return null;
    }

    private Lien getLien(Object entite) {
        if (entite instanceof Personnage) return ((Personnage) entite).lien;
        if (entite instanceof Lieux)      return ((Lieux) entite).lien;
        if (entite instanceof Evenement)  return ((Evenement) entite).lien;
        return null;
    }


    static class LienDto {
        String cibleType; int cibleId; String cibleNom; List<String> types;
        LienDto(String t, int i, String n, List<String> ty) { cibleType = t; cibleId = i; cibleNom = n; types = ty; }
    }
    static class LienEntrant {
        String sourceType; int sourceId;
        String cibleType;  int cibleId;
        String type;
    }
}
