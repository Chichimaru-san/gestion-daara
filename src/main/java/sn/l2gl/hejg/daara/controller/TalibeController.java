package sn.l2gl.hejg.daara.controller;


import com.github.lgooddatepicker.components.DatePicker;
import sn.l2gl.hejg.daara.exception.TalibeIntrouvableException;
import sn.l2gl.hejg.daara.model.dao.TalibeDao;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.util.CsvExporter;
import sn.l2gl.hejg.daara.view.TalibeView;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;


public class TalibeController {
    private final TalibeDao dao = new TalibeDao();
    private final TalibeView view;

    // Talibe en cours d'edition
    private Talibe enCours;

    // constructeur
    public TalibeController(TalibeView view) {
        this.view = view;
        view.chargerClasse(classeDao.listerTous());

        // connexion entre dao et view via controller
        brancherEvenement();

        rafraichir();
    }

    public void brancherEvenement() {
        view.getBoutonChercher().addActionListener(e -> rechercher());
        view.getBoutonTout().addActionListener(e -> {
            view.getChampRechercheNom().setText("");
            rafraichir();
        });
        view.getBoutonNouveau().addActionListener(e -> reinitialiser());
        view.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        view.getBoutonSupprimer().addActionListener(e -> supprimer());
        view.getBoutonExporter().addActionListener(e -> exporter());
        view.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirDepuisSelection();
        });
    }

    /**
     * Recharge la table depuis la db.
     */
    public void rafraichir() {
        view.afficher(dao.listerTous());
    }

    /**
     * Receive user input and depending on wether it's blank or not, it'll display all or result of the search
     */
    private void rechercher() {

        String input = view.getChampRechercheNom().getText().trim();

        List<Talibe> resultats = input.isEmpty()
                ? dao.listerTous()
                : dao.rechercherParNom(input);
        view.afficher(resultats);
    }

    private void remplirDepuisSelection() {
        String matricule = view.getMatriculeSelectionne();
        if (matricule == null) return;
        dao.trouver(matricule).ifPresent(t -> {
            enCours = t;
            view.remplir(t);
        });
    }

    private void enregistrer() {
        // Recuperer les inputs
        String matricule = view.getChampMatricule().getText().trim();
        String prenom = view.getChampPrenom().getText().trim();
        String nom = view.getChampNom().getText().trim();
        LocalDate dateNaissance = view.getChampDateNaissance().getDate();

        Classe classe = (Classe) view.getComboClasse().getSelectedItem();


        String nomTuteur = view.getChampTuteur().getText().trim();
        String telephoneTuteur = view.getChampTelephoneTuteur().getText().trim();


        // Verifie la validite des inputs

        if (validerFormulaire() != null) {
            JOptionPane.showMessageDialog(view, validerFormulaire(),
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // inserer si en cours est null sinon modifier
        if (enCours == null) {
            if (dao.trouver(matricule).isPresent()) {
                JOptionPane.showMessageDialog(view, "Ce matricule existe déjà .",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.inserer(new Talibe(matricule, prenom, nom, dateNaissance, nomTuteur, telephoneTuteur, classe)); //TODO: replace now by the form date
        } else {
            enCours.setPrenom(prenom);
            enCours.setNom(nom);
            enCours.setNomTuteur(nomTuteur);
            enCours.setTelephoneTuteur(telephoneTuteur);
            enCours.setClasse(classe);
            dao.modifier(enCours);
        }

        //reinitialiser();
        rafraichir();
    }

    // validation du formulaire - retourne un msg d'erreur ou null
    private String validerFormulaire() {

        if (view.getChampMatricule()
                .getText()
                .trim()
                .isEmpty()) {

            return "Le matricule est obligatoire.";
        }

        if (view.getChampPrenom()
                .getText()
                .trim()
                .isEmpty()) {

            return "Le prénom est obligatoire.";
        }

        if (view.getChampNom()
                .getText()
                .trim()
                .isEmpty()) {

            return "Le nom est obligatoire.";
        }


        if (view.getChampDateNaissance()
                .getDate() == null) {

            return "La date de naissance est obligatoire.";
        }

        if (view.getChampDateNaissance().getDate().isAfter(LocalDate.now())) {
            return "La date de naissance ne peut pas être dans le futur";
        }

        if (Period.between(view.getChampDateNaissance().getDate(), LocalDate.now()).getYears() < 2) {
            return "L'âge minimum requis est de 2 ans";
        }

        if (view.getComboClasse()
                .getSelectedItem() == null) {

            return "Veuillez sélectionner une classe.";
        }

        if (view.getChampTuteur()
                .getText()
                .trim()
                .isEmpty()) {

            return "Le nom du tuteur est obligatoire.";
        }

        if (view.getChampTelephoneTuteur()
                .getText()
                .trim()
                .isEmpty()) {

            return "Le numero du tuteur est obligatoire.";

        }

        if (view.getChampTelephoneTuteur().getText()
                .trim().matches("\\d{9}")) {
            return "Le numero de telephone du tuteur doit contenir exactement 9 chiffres";
        }

        return null;
    }

    private void supprimer() {
        String matricule = view.getMatriculeSelectionne();
        if (matricule == null) {
            JOptionPane.showMessageDialog(view, "Sélectionnez un talibe à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(view,
                "Supprimer le talibe « " + matricule + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
            reinitialiser();
            rafraichir();
        } catch (TalibeIntrouvableException ex) {

            JOptionPane.showMessageDialog(
                    view,
                    ex.getMessage(),
                    "Talibe introuvable",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    view,
                    "Erreur lors de la suppression.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }


    }

    // exporter csv
    //TODO: comment that part   
    private void exporter() {


        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exporter talibes");

        int choix = chooser.showSaveDialog(view);

        if (choix != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fichier = chooser.getSelectedFile();

        try {

            List<Talibe> talibes = dao.listerTous();

            String[] entetes = {
                    "Matricule",
                    "Prenom",
                    "Nom",
                    "DateNaissance",
                    "Classe",
                    "NomTuteur",
                    "TelephoneTuteur"
            };

            List<String[]> lignes = new ArrayList<>();

            for (Talibe t : talibes) {

                lignes.add(new String[]{
                        t.getMatricule(),
                        t.getPrenom(),
                        t.getNom(),
                        String.valueOf(t.getDateNaissance()),
                        t.getClasse().getLibelle(),
                        t.getNomTuteur(),
                        t.getTelephoneTuteur()
                });
            }

            CsvExporter.exporter(
                    fichier,
                    entetes,
                    lignes
            );

            JOptionPane.showMessageDialog(
                    view,
                    "Export terminé avec succès."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    view,
                    ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void reinitialiser() {
        enCours = null;
        view.reinitialiser();
    }

}
