package sn.l2gl.hejg.daara.controller;


import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.enums.Niveau;
import sn.l2gl.hejg.daara.model.dao.ClasseDao;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.view.ClasseView;

import javax.swing.*;
import java.util.List;


public class ClasseController {

    private final ClasseDao dao = new ClasseDao();
    private final ClasseView vue;


    private Classe enCours;

    public ClasseController(ClasseView vue) {
        this.vue = vue;

        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> { vue.getChampRecherche().setText(""); rafraichir(); });
        vue.getBoutonNouveau().addActionListener(e -> reinitialiser());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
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

    private void enregistrer() {
        String code = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau = (Niveau) vue.getChampNiveau().getSelectedItem();

        if (code.isEmpty() || libelle.isEmpty() || niveau == null) {
            JOptionPane.showMessageDialog(vue, "Le code, le libellé et le niveau sont obligatoires.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (enCours == null) {
            if (dao.trouver(code).isPresent()) {
                JOptionPane.showMessageDialog(vue, "Ce code de Classe existe déjà.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.inserer(new Classe(code, libelle, niveau));
        } else {
            enCours.setLibelle(libelle);
            enCours.setNiveau(niveau); // oublié dans la version précédente
            dao.modifier(enCours);
        }

        reinitialiser();
        rafraichir();
    }

    private void supprimer() {
        String code = vue.getCodeSelectionne();
        if (code == null) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez une classe à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer la classe « " + code + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(code);
            reinitialiser();
            rafraichir();
        } catch (SuppressionImpossibleException ex) {
            JOptionPane.showMessageDialog(vue,
                    "Suppression impossible !",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reinitialiser() {
        enCours = null;
        vue.reinitialiser();
    }
}