package com.forge.api;

import com.forge.api.elements.*;
import com.forge.api.temporalite.Calendrier;
import com.forge.api.temporalite.Date;
import com.forge.api.vueglobale.Bibliotheque;
import com.forge.api.vueglobale.Livre;
import com.forge.api.vueglobale.Univers;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ForgeTests {

    // ==================== HELPERS ====================

    private boolean compareGrille(Calendrier cal, int[] anneesAttendues) {
        if (cal.grille.size() != anneesAttendues.length) return false;
        for (int i = 0; i < anneesAttendues.length; i++) {
            if (cal.grille.get(i).tabdate.get(0).c != anneesAttendues[i]) return false;
        }
        return true;
    }

    private Calendrier calendrierAvecTroisDates() {
        Calendrier cal = new Calendrier(new Date(2099, 12, 31), new Date(2000, 1, 1));
        cal.ajouterDate(new Date(2020, 1, 1));
        cal.ajouterDate(new Date(2025, 6, 15));
        cal.ajouterDate(new Date(2030, 12, 31));
        return cal;
    }

    private Personnage frodonVivant() {
        Personnage p = new Personnage(100, "Baggins", "Frodon", "Porteur de l'Anneau");
        p.naissance(new Date(1368, 1, 1));
        p.mort(new Date(1421, 1, 1));
        return p;
    }

    // ==================== CALENDRIER (4) ====================

    @Test
    void calendrier_grilleInitialeTriee() {
        Calendrier cal = calendrierAvecTroisDates();
        assertTrue(compareGrille(cal, new int[]{2020, 2025, 2030}));
    }

    @Test
    void calendrier_changerdate_index1_vers2023() {
        Calendrier cal = calendrierAvecTroisDates();
        cal.changerdate(1, new Date(2023, 3, 10));
        assertTrue(compareGrille(cal, new int[]{2020, 2023, 2030}));
    }

    @Test
    void calendrier_changerdate_refuseDoublon() {
        Calendrier cal = calendrierAvecTroisDates();
        cal.changerdate(1, new Date(2023, 3, 10));
        cal.changerdate(1, new Date(2020, 1, 1)); // doublon volontaire
        assertTrue(compareGrille(cal, new int[]{2020, 2023, 2030}));
    }

    @Test
    void calendrier_changerdate_refuseHorsBornes() {
        Calendrier cal = calendrierAvecTroisDates();
        cal.changerdate(0, new Date(2200, 1, 1)); // hors bornes volontaire
        assertTrue(compareGrille(cal, new int[]{2020, 2025, 2030}));
    }

    // ==================== PERSONNAGE (3) ====================

    @Test
    void personnage_vivantAvantDeces() {
        Personnage p = new Personnage(100, "Baggins", "Frodon", "");
        p.naissance(new Date(1368, 1, 1));
        assertTrue(p.estcequevivant(new Date(1400, 1, 1)));
    }

    @Test
    void personnage_vivantApresNaissanceSansDeces() {
        Personnage p = new Personnage(100, "Baggins", "Frodon", "");
        p.naissance(new Date(1368, 1, 1));
        p.mort(new Date(1421, 1, 1));
        assertTrue(p.estcequevivant(new Date(1400, 1, 1)));
    }

    @Test
    void personnage_mortApresDeces() {
        Personnage p = frodonVivant();
        assertFalse(p.estcequevivant(new Date(1500, 1, 1)));
    }

    // ==================== LIEN (4) ====================

    @Test
    void lien_contientDeuxPersonnages() {
        Lieux comte = new Lieux(200, "Comte", "Village");
        comte.lien.creelien(new Personnage(100, "Baggins", "Frodon", ""));
        comte.lien.creelien(new Personnage(101, "Le Gris", "Gandalf", ""));
        assertEquals(2, comte.lien.recuperepers().size());
    }

    @Test
    void lien_estdedans_personnageAjoute() {
        Lieux comte = new Lieux(200, "Comte", "Village");
        Personnage p1 = new Personnage(100, "Baggins", "Frodon", "");
        comte.lien.creelien(p1);
        assertTrue(comte.lien.estdedans(p1));
    }

    @Test
    void lien_estdedans_personnageJamaisAjoute() {
        Lieux comte = new Lieux(200, "Comte", "Village");
        Personnage p1 = new Personnage(100, "Baggins", "Frodon", "");
        Personnage p3 = new Personnage(102, "Skywalker", "Luke", "");
        comte.lien.creelien(p1);
        assertFalse(comte.lien.estdedans(p3));
    }

    @Test
    void lien_refuseDoublon() {
        Lieux comte = new Lieux(200, "Comte", "Village");
        Personnage p1 = new Personnage(100, "Baggins", "Frodon", "");
        comte.lien.creelien(p1);
        comte.lien.creelien(p1); // doublon
        assertEquals(1, comte.lien.recuperepers().size());
    }

    // ==================== UNIVERS (8) ====================

    private Univers[] construireDeuxUnivers() {
        Personnage p1 = new Personnage(100, "Baggins", "Frodon", "");
        Personnage p2 = new Personnage(101, "Le Gris", "Gandalf", "");
        Personnage p3 = new Personnage(102, "Skywalker", "Luke", "");

        Univers u1 = new Univers(10, "Terre du Milieu");
        Univers u2 = new Univers(11, "Galaxie Lointaine");
        u1.ajoutepersonnage(p1);
        u1.ajoutepersonnage(p2);
        u2.ajoutepersonnage(p3);

        u1.ajouteLieux(new Lieux(200, "Comte", "Village"));
        u1.ajouteLieux(new Lieux(201, "Fondcombe", "Vallee"));
        u2.ajouteLieux(new Lieux(202, "Tatooine", "Planete"));

        Evenement e1 = new Evenement(300, "Conseil d'Elrond", "");
        e1.lien.creelien(p2);
        Evenement e2 = new Evenement(301, "Destruction de l'Anneau", "");
        e2.lien.creelien(p1);
        u1.ajouteEvenement(e1);
        u1.ajouteEvenement(e2);

        return new Univers[]{u1, u2};
    }

    @Test
    void univers_u1_aDeuxPersonnages() {
        assertEquals(2, construireDeuxUnivers()[0].listePersonnages.size());
    }

    @Test
    void univers_u1_aDeuxLieux() {
        assertEquals(2, construireDeuxUnivers()[0].listeLieux.size());
    }

    @Test
    void univers_u1_aDeuxEvenements() {
        assertEquals(2, construireDeuxUnivers()[0].listeEvenements.size());
    }

    @Test
    void univers_u2_aUnPersonnage() {
        assertEquals(1, construireDeuxUnivers()[1].listePersonnages.size());
    }

    @Test
    void univers_u2_aUnLieu() {
        assertEquals(1, construireDeuxUnivers()[1].listeLieux.size());
    }

    @Test
    void univers_u2_aZeroEvenement() {
        assertEquals(0, construireDeuxUnivers()[1].listeEvenements.size());
    }

    @Test
    void evenement_e1_contientGandalf() {
        Univers u1 = construireDeuxUnivers()[0];
        Personnage gandalf = u1.listePersonnages.get(1);
        assertTrue(u1.listeEvenements.get(0).lien.estdedans(gandalf));
    }

    @Test
    void evenement_e2_contientFrodon() {
        Univers u1 = construireDeuxUnivers()[0];
        Personnage frodon = u1.listePersonnages.get(0);
        assertTrue(u1.listeEvenements.get(1).lien.estdedans(frodon));
    }

    // ==================== LIEUX PERIODES (4) ====================

    @Test
    void lieux_ajoutPremierePeriodeSurVide() {
        Lieux l = new Lieux(500);
        assertTrue(l.ajoutelieux("Lugdunum", "Ville", new Date(1900, 1, 1), new Date(-43, 1, 1)));
    }

    @Test
    void lieux_ajoutDeuxiemePeriodeApres() {
        Lieux l = new Lieux(500);
        l.ajoutelieux("Lugdunum", "Ville", new Date(1900, 1, 1), new Date(-43, 1, 1));
        assertTrue(l.ajoutelieux("Lyon", "Ville", new Date(2025, 1, 1), new Date(1900, 1, 1)));
    }

    @Test
    void lieux_refusPeriodeChevauchante() {
        Lieux l = new Lieux(500);
        l.ajoutelieux("Lugdunum", "Ville", new Date(1900, 1, 1), new Date(-43, 1, 1));
        l.ajoutelieux("Lyon", "Ville", new Date(2025, 1, 1), new Date(1900, 1, 1));
        assertFalse(l.ajoutelieux("Intrus", "Ville", new Date(2000, 1, 1), new Date(1000, 1, 1)));
    }

    @Test
    void lieux_refusPeriodeInversee() {
        Lieux l = new Lieux(500);
        assertFalse(l.ajoutelieux("Invalide", "Ville", new Date(1000, 1, 1), new Date(2000, 1, 1)));
    }

    // ==================== BIBLIOTHEQUE (4) ====================

    private Bibliotheque biblioDeuxLivres() {
        Univers u1 = construireDeuxUnivers()[0];
        Univers u2 = construireDeuxUnivers()[1];
        Bibliotheque b = new Bibliotheque(1, "Mediatheque Centrale", "Public");
        Livre l1 = new Livre("Le Seigneur des Anneaux", "Fantastique", "");
        l1.id = 1000;
        l1.universliste.add(u1);
        Livre l2 = new Livre("Star Wars", "Science-Fiction", "");
        l2.id = 1001;
        l2.universliste.add(u2);
        b.ajoutelivre(l1);
        b.ajoutelivre(l2);
        return b;
    }

    @Test
    void bibliotheque_contientDeuxLivres() {
        assertEquals(2, biblioDeuxLivres().livreliste.size());
    }

    @Test
    void bibliotheque_filtrageFantastique() {
        ArrayList<Livre> res = biblioDeuxLivres().filtragepartype("Fantastique");
        assertEquals(1, res.size());
    }

    @Test
    void bibliotheque_filtrageScienceFiction() {
        ArrayList<Livre> res = biblioDeuxLivres().filtragepartype("Science-Fiction");
        assertEquals(1, res.size());
    }

    @Test
    void bibliotheque_filtrageHistoriqueVide() {
        ArrayList<Livre> res = biblioDeuxLivres().filtragepartype("Historique");
        assertEquals(0, res.size());
    }
}
