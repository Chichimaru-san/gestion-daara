package sn.l2gl.hejg.daara.view;

import lombok.Getter;
import sn.l2gl.hejg.daara.model.models.Talibe;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

@Getter
//to do: add class en jCombo (select)
public class TalibeView extends JPanel {

    // Table modele lecture seule
    private final DefaultTableModel modele = new DefaultTableModel(new String[]{
            "Matricule", "Prenom", "Nom","Date Naissance", "Tuteur", "Telephone Tuteur"
    }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // empeche l'edition dans la table
        }
    };
    private final JTable table = new JTable(modele); //creation de la table à partir du model

    // Recherche - Composants
    private final JTextField champRechercheNom = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Formulaire - field
    private final JTextField champMatricule = new JTextField(10);
    private final JTextField champPrenom = new JTextField(20);
    private final JTextField champNom = new JTextField(20);
    private final JTextField champDateNaissance = new JTextField(20);
    private final JTextField champTuteur = new JTextField(20);
    private final JTextField champTelephoneTuteur = new JTextField(20);

    // Formulaire - button
    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonEnregistrer = new JButton("Enregistrer"); // when edit
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter"); // csv

    //
    public TalibeView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireRecherche(), BorderLayout.NORTH); // recherche en haut
        add(new JScrollPane(table), BorderLayout.CENTER); // table au centre
        add(construireFormulaire(), BorderLayout.SOUTH); // formulaire en bas
    }

    // Search bar - Creation
    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par nom"));
        panel.add(new JLabel("Nom :"));
        panel.add(champRechercheNom);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }

    // Formulaire - Creation
    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(6, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Talibe"));
        saisie.add(new JLabel("Matricule :"));
        saisie.add(champMatricule);
        saisie.add(new JLabel("Prenom :"));
        saisie.add(champPrenom);
        saisie.add(new JLabel("Nom :"));
        saisie.add(champNom);
        saisie.add(new JLabel("Date Naissance :"));
        saisie.add(champDateNaissance);
        saisie.add(new JLabel("Nom Tuteur :"));
        saisie.add(champTuteur);
        saisie.add(new JLabel("Telephone Tuteur :"));
        saisie.add(champTelephoneTuteur);

        // positionnement des btn du form
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actions.add(boutonNouveau);
        actions.add(boutonEnregistrer);
        actions.add(boutonSupprimer);
        actions.add(boutonExporter);

        // assemblage du form
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(saisie, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.SOUTH);
        return bas;
    }

    // --- Méthodes appelées par le contrôleur pour rafraîchir l'affichage ---

    /** Remplit la table à partir des talibes fournies par le contrôleur. */
    public void afficher(List<Talibe> talibes) {
        modele.setRowCount(0); // reinitialisation de la table
        for (Talibe t : talibes) { // affichage de chaque objet Talibe
            modele.addRow(new Object[]{
                    t.getMatricule(),
                    t.getPrenom(),
                    t.getNom(),
                    t.getDateNaissance(),
                    t.getNomTuteur(),
                    t.getTelephoneTuteur()
            });
        }
    }

    /**
     * Recopie une talibe dans le formulaire (mode édition).
     */
    public void remplir(Talibe t) {
        champMatricule.setText(t.getMatricule());
        champMatricule.setEditable(false); // empeche le matricule d'etre modifie (primary key)
        champPrenom.setText(t.getPrenom());
        champNom.setText(t.getNom());
        champDateNaissance.setText(String.valueOf(t.getDateNaissance()));
        champTuteur.setText(t.getNomTuteur());
        champTelephoneTuteur.setText(t.getTelephoneTuteur());
    }

    /**
     * Vide le formulaire (mode création).
     */
    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champPrenom.setText("");
        champNom.setText("");
        champDateNaissance.setText("");
        champTuteur.setText("");
        champTelephoneTuteur.setText("");
        table.clearSelection();
        champMatricule.requestFocusInWindow();
    }

    /**
     * Matricule de la ligne sélectionnée dans la table, ou null si aucune.
     */
    public String getMatriculeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}
