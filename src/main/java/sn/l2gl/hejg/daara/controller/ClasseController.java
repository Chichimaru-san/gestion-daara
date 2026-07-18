package sn.l2gl.hejg.daara.controller;

import sn.l2gl.hejg.daara.enums.Niveau;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.dao.ClasseDao;
import sn.l2gl.hejg.daara.model.dao.MaitreDao;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.util.CsvExporter;
import sn.l2gl.hejg.daara.view.ClasseView;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//modification de la classe ClasseController
public class ClasseController {

    private final ClasseDao  dao       = new ClasseDao();
    private final MaitreDao  maitreDao = new MaitreDao();
    private final ClasseView vue;
    private Classe enCours;

    public ClasseController(ClasseView vue) {
        this.vue = vue;

        // Charger les maitres dans le comboBox au demarrage
        vue.chargerMaitres(maitreDao.listerTous());

        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> {
            vue.getChampRecherche().setText("");
            rafraichir();
        });
        vue.getBoutonNouveau().addActionListener(e -> reinitialiser());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonExporter().addActionListener(e -> exporter());
        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirDepuisSelection();
        });

        rafraichir();
    }

    public void rafraichir() {
        vue.afficher(dao.listerTous());
    }

    private void rechercher() {
        String texte = vue.getChampRecherche().getText().trim();
        List<Classe> resultats = texte.isEmpty()
                ? dao.listerTous()
                : dao.rechercherParLibellle(texte);
        vue.afficher(resultats);
    }

    private void remplirDepuisSelection() {
        String code = vue.getCodeSelectionne();
        if (code == null) return;
        dao.trouver(code).ifPresent(c -> {
            enCours = c;
            vue.remplir(c);
        });
    }

    private void afficherAvertissement(String msg) {
        JOptionPane.showMessageDialog(vue, msg, "Avertissement", JOptionPane.WARNING_MESSAGE);
    }

    private void exporter() {
        int nbLignes = vue.getModele().getRowCount();
        if (nbLignes == 0) {
            afficherAvertissement("Aucune donnée à exporter.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Enregistrer le CSV des Classes");
        chooser.setSelectedFile(new File("classes.csv"));

        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION)
            return;

        File fichier = chooser.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".csv"))
            fichier = new File(fichier.getAbsolutePath() + ".csv");

        String[] entetes = { "code", "libelle", "niveau", "maitre" };
        List<String[]> lignes = new ArrayList<>();
        for (int i = 0; i < nbLignes; i++) {
            lignes.add(new String[] {
                    valOuVide(vue.getModele().getValueAt(i, 0)),
                    valOuVide(vue.getModele().getValueAt(i, 1)),
                    valOuVide(vue.getModele().getValueAt(i, 2)),
                    valOuVide(vue.getModele().getValueAt(i, 3))
            });
        }

        try {
            CsvExporter.exporter(fichier, entetes, lignes);
            afficherInfo("Export réussi :\n" + fichier.getAbsolutePath());
        } catch (IOException ex) {
            afficherErreur("Erreur lors de l'export : " + ex.getMessage());
        }
    }

    private String valOuVide(Object val) {
        return val == null ? "" : val.toString();
    }

    private void afficherInfo(String msg) {
        JOptionPane.showMessageDialog(vue, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherErreur(String msg) {
        JOptionPane.showMessageDialog(vue, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void enregistrer() {
        String code    = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau  = (Niveau) vue.getChampNiveau().getSelectedItem();
        Maitre maitre  = (Maitre) vue.getChampMaitre().getSelectedItem();

        // 1. Contrôle de présence des champs obligatoires
        if (code.isEmpty() || libelle.isEmpty() || niveau == null || maitre == null) {
            afficherAvertissement("Le code, le libelle, le niveau et le maitre sont obligatoires.");
            return;
        }

        // ── CONTRÔLES SUR LE LIBELLÉ AJOUTÉS ICI ──
        
        // 2. Contrôle de longueur minimale
        if (libelle.length() < 3) {
            afficherAvertissement("Le libellé de la classe doit contenir au moins 3 caractères (ex: Classe A, Niveau 1).");
            vue.getChampLibelle().requestFocusInWindow();
            return;
        }

        // 3. Contrôle numérique (pas uniquement des chiffres)
        if (libelle.matches("^[0-9\\-+., ]+$")) {
            afficherAvertissement("Le libellé ne peut pas être composé uniquement de chiffres ou de symboles.");
            vue.getChampLibelle().requestFocusInWindow();
            return;
        }

        // 4. Contrôle des caractères interdits
        if (!libelle.matches("^[a-zA-Z0-9 áàâäãåçéèêëíìîïñóòôöõúùûüýÿæœÁÀÂÄÃÅÇÉÈÊËÍÌÎÏÑÓÒÔÖÕÚÙÛÜÝŸÆŒ\\-'_ ]+$")) {
            afficherAvertissement("Le libellé contient des caractères invalides. N'utilisez pas de symboles spéciaux (@, #, $, %, etc.).");
            vue.getChampLibelle().requestFocusInWindow();
            return;
        }
        
        // ──────────────────────────────────────────

        if (enCours == null) {
            if (dao.trouver(code).isPresent()) {
                afficherAvertissement("Ce code de Classe existe deja.");
                return;
            }
            dao.inserer(new Classe(code, libelle, niveau, maitre, null));
        } else {
            enCours.setLibelle(libelle);
            enCours.setNiveau(niveau);
            enCours.setMaitre(maitre);
            dao.modifier(enCours);
        }

        reinitialiser();
        rafraichir();
    }

    private void supprimer() {
        String code = vue.getCodeSelectionne();
        if (code == null) {
            JOptionPane.showMessageDialog(vue,
                    "Selectionnez une classe a supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer la classe " + code + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(code);
            reinitialiser();
            rafraichir();
        } catch (SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue,
                    "Suppression impossible : des talibes sont rattaches a cette classe !",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reinitialiser() {
        enCours = null;
        vue.chargerMaitres(maitreDao.listerTous());
        vue.reinitialiser();
    }
}