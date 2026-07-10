package sn.l2gl.hejg.daara.controller;

import sn.l2gl.hejg.daara.enums.Niveau;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.dao.ClasseDao;
import sn.l2gl.hejg.daara.model.dao.MaitreDao;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.view.ClasseView;

import javax.swing.*;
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
        String code    = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau  = (Niveau) vue.getChampNiveau().getSelectedItem();
        Maitre maitre  = (Maitre) vue.getChampMaitre().getSelectedItem();

        if (code.isEmpty() || libelle.isEmpty() || niveau == null || maitre == null) {
            JOptionPane.showMessageDialog(vue,
                "Le code, le libelle, le niveau et le maitre sont obligatoires.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (enCours == null) {
            if (dao.trouver(code).isPresent()) {
                JOptionPane.showMessageDialog(vue,
                    "Ce code de Classe existe deja.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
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