package sn.l2gl.hejg.daara.controller;

import sn.l2gl.hejg.daara.exception.MaitreDejaExistantException;
import sn.l2gl.hejg.daara.exception.MaitreIntrouvableException;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.dao.MaitreDao;
import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.util.CsvExporter;
import sn.l2gl.hejg.daara.view.MaitreView;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaitreControler {

    private final MaitreDao dao = new MaitreDao();
    private final MaitreView vue;
    private Maitre enCours; // null = création, sinon = modification

    public MaitreControler(MaitreView vue) {
        this.vue = vue;
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonAjouter().addActionListener(e -> preparer());
        vue.getBoutonModifier().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonExporter().addActionListener(e -> exporter());

        vue.getTable().getSelectionModel()
                .addListSelectionListener(this::selectionnerLigne);

        rafraichir();
    }



    private void rafraichir() {
        vue.afficher(dao.listerTous());
        vue.reinitialiser();
        enCours = null;
    }

    private void rechercher() {
        String critere = vue.getChampRecherche().getText().trim();
        if (critere.isEmpty()) {
            rafraichir();
            return;
        }

        vue.afficher(dao.rechercherParNom(critere));
    }



    private void selectionnerLigne(ListSelectionEvent evt) {
        if (evt.getValueIsAdjusting()) return;
        int ligne = vue.getTable().getSelectedRow();
        if (ligne < 0) return;

        String matricule = (String) vue.getModele().getValueAt(ligne, 0);


        dao.trouver(matricule).ifPresentOrElse(
                m -> {
                    enCours = m;
                    vue.remplir(Optional.of(m));
                },
                () -> afficherErreur("Maître introuvable en base : " + matricule)
        );
    }


    private void preparer() {
        enCours = null;
        vue.reinitialiser();
    }

    private void enregistrer() {
        String matricule  = vue.getChampMatricule().getText().trim();
        String nomComplet = vue.getChampNomComplet().getText().trim();
        String telephone  = vue.getChampTelephone().getText().trim();

        // ── Validation ──
        if (matricule.isEmpty()) {
            afficherAvertissement("Le matricule est obligatoire.");
            vue.getChampMatricule().requestFocusInWindow();
            return;
        }
        if (nomComplet.isEmpty()) {
            afficherAvertissement("Le nom complet est obligatoire.");
            vue.getChampNomComplet().requestFocusInWindow();
            return;
        }

        if (enCours == null) {

            Maitre nouveau = new Maitre(matricule, nomComplet, telephone, null);
            try {
                dao.inserer(nouveau);
                afficherInfo("Maître « " + nomComplet + " » ajouté avec succès.");
            } catch (MaitreDejaExistantException ex) {
                afficherErreur("Le matricule « " + matricule + " » est déjà utilisé.");
                return;
            }
        } else {

            enCours.setNomComplet(nomComplet);
            enCours.setTelephone(telephone);
            try {
                dao.modifier(enCours);   // retourne Optional<Maitre>, on ignore le retour ici
                afficherInfo("Maître « " + nomComplet + " » modifié avec succès.");
            } catch (MaitreIntrouvableException ex) {
                afficherErreur("Maître introuvable : " + ex.getMessage());
                return;
            }
        }
        rafraichir();
    }



    private void supprimer() {
        if (enCours == null) {
            afficherAvertissement("Sélectionnez d'abord un maître dans la liste.");
            return;
        }

        int rep = JOptionPane.showConfirmDialog(
                vue,
                "Supprimer le maître « " + enCours.getNomComplet() + " » ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (rep != JOptionPane.YES_OPTION) return;

        try {

            dao.supprimer(enCours.getMatricule());
            afficherInfo("Maître supprimé avec succès.");
            rafraichir();
        } catch (MaitreIntrouvableException ex) {
            afficherErreur("Maître introuvable : " + ex.getMessage());
        } catch (SuppressionImpossibleException ex) {
            afficherErreur("Suppression impossible :\n" + ex.getMessage());
        }
    }

// exporter
    private void exporter() {
        int nbLignes = vue.getModele().getRowCount();
        if (nbLignes == 0) {
            afficherAvertissement("Aucune donnée à exporter.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Enregistrer le CSV des Maîtres");
        chooser.setSelectedFile(new File("maitres.csv"));

        if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        File fichier = chooser.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".csv"))
            fichier = new File(fichier.getAbsolutePath() + ".csv");

        String[] entetes = {"matricule", "nomComplet", "telephone"};
        List<String[]> lignes = new ArrayList<>();
        for (int i = 0; i < nbLignes; i++) {
            lignes.add(new String[]{
                    valOuVide(vue.getModele().getValueAt(i, 0)),
                    valOuVide(vue.getModele().getValueAt(i, 1)),
                    valOuVide(vue.getModele().getValueAt(i, 2))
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
        JOptionPane.showMessageDialog(vue, msg, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherAvertissement(String msg) {
        JOptionPane.showMessageDialog(vue, msg, "Avertissement",
                JOptionPane.WARNING_MESSAGE);
    }

    private void afficherErreur(String msg) {
        JOptionPane.showMessageDialog(vue, msg, "Erreur",
                JOptionPane.ERROR_MESSAGE);
    }
}