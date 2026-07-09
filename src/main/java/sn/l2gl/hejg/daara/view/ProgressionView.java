package sn.l2gl.hejg.daara.view;

import sn.l2gl.hejg.daara.controller.ProgressionController;
import sn.l2gl.hejg.daara.model.models.Progression;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.view.ui.UiThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProgressionView extends JPanel {

    // ── Composants du formulaire ──
    private JTextField txtId;
    private JComboBox<Talibe> comboTalibe;
    private JTextField txtSourate;
    private JTextField txtNombreVersets;
    private JTextField txtDateEvaluation;
    private JTextField txtAppreciation;

    // ── Recherche par Talibe ──
    private JComboBox<Talibe> comboRechercheTalibe;
    private JButton btnRechercher;

    // ── Boutons ──
    private JButton btnAjouter;
    private JButton btnModifier;
    private JButton btnSupprimer;
    private JButton btnEffacer;
    private JButton btnExporter;

    // ── Tableau ──
    private JTable table;
    private DefaultTableModel tableModel;

    // ── Controleur ──
    private ProgressionController controller;

    public ProgressionView() {
        UiThemeManager.appliquerPanelPrincipal(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panneauHaut = new JPanel(new BorderLayout());
        panneauHaut.add(creerPanneauFormulaire(), BorderLayout.CENTER);
        panneauHaut.add(creerPanneauBoutons(),    BorderLayout.SOUTH);

        add(panneauHaut,           BorderLayout.NORTH);
        add(creerPanneauTableau(), BorderLayout.CENTER);
        add(creerPanneauRecherche(), BorderLayout.SOUTH);

        controller = new ProgressionController(this);
        chargerTableau();
    }

    // ── Charger les talibes dans le comboBox ──
    public void chargerTalibes(List<Talibe> talibes) {
        comboTalibe.removeAllItems();
        comboRechercheTalibe.removeAllItems();
        for (Talibe t : talibes) {
            comboTalibe.addItem(t);
            comboRechercheTalibe.addItem(t);
        }
    }

    // ──────────────────────────────────────────
    //  FORMULAIRE
    // ──────────────────────────────────────────
    private JPanel creerPanneauFormulaire() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Informations Progression"));

        txtId              = new JTextField();
        comboTalibe        = new JComboBox<>();
        txtSourate         = new JTextField();
        txtNombreVersets   = new JTextField();
        txtDateEvaluation  = new JTextField();
        txtAppreciation    = new JTextField();

        txtId.setEditable(false);
        txtId.setBackground(new Color(230, 230, 230));

        panel.add(new JLabel("ID (auto) :"));
        panel.add(txtId);
        panel.add(new JLabel("Talibe :"));
        panel.add(comboTalibe);
        panel.add(new JLabel("Sourate :"));
        panel.add(txtSourate);
        panel.add(new JLabel("Nombre de versets :"));
        panel.add(txtNombreVersets);
        panel.add(new JLabel("Date evaluation (AAAA-MM-JJ) :"));
        panel.add(txtDateEvaluation);
        panel.add(new JLabel("Appreciation :"));
        panel.add(txtAppreciation);

        UiThemeManager.appliquerPanelSecondaire(panel);
        UiThemeManager.appliquerChampTexte(txtId);
        UiThemeManager.appliquerComboBox(comboTalibe);
        UiThemeManager.appliquerChampTexte(txtSourate);
        UiThemeManager.appliquerChampTexte(txtNombreVersets);
        UiThemeManager.appliquerChampTexte(txtDateEvaluation);
        UiThemeManager.appliquerChampTexte(txtAppreciation);

        return panel;
    }

    // ──────────────────────────────────────────
    //  BOUTONS
    // ──────────────────────────────────────────
    private JPanel creerPanneauBoutons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        btnAjouter   = new JButton("Ajouter");
        btnModifier  = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnEffacer   = new JButton("Effacer");
        btnExporter  = new JButton("Exporter CSV");

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnEffacer);
        panel.add(btnExporter);

        UiThemeManager.appliquerPanelSecondaire(panel);
        UiThemeManager.appliquerBouton(btnAjouter);
        UiThemeManager.appliquerBouton(btnModifier);
        UiThemeManager.appliquerBouton(btnSupprimer);
        UiThemeManager.appliquerBouton(btnEffacer);
        UiThemeManager.appliquerBouton(btnExporter);

        btnAjouter.addActionListener(e -> {
            if (controller.ajouterProgression(
                    getMatriculeSelectionne(),
                    txtSourate.getText().trim(),
                    txtNombreVersets.getText().trim(),
                    txtDateEvaluation.getText().trim(),
                    txtAppreciation.getText().trim())) {
                effacerFormulaire();
                chargerTableau();
            }
        });

        btnModifier.addActionListener(e -> {
            if (controller.modifierProgression(
                    txtId.getText().trim(),
                    getMatriculeSelectionne(),
                    txtSourate.getText().trim(),
                    txtNombreVersets.getText().trim(),
                    txtDateEvaluation.getText().trim(),
                    txtAppreciation.getText().trim())) {
                effacerFormulaire();
                chargerTableau();
            }
        });

        btnSupprimer.addActionListener(e -> {
            if (controller.supprimerProgression(txtId.getText().trim())) {
                effacerFormulaire();
                chargerTableau();
            }
        });

        btnEffacer.addActionListener(e -> effacerFormulaire());
        btnExporter.addActionListener(e -> exporterCSV());

        return panel;
    }

    // ──────────────────────────────────────────
    //  RECHERCHE PAR TALIBE (en bas)
    // ──────────────────────────────────────────
    private JPanel creerPanneauRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par talibe"));

        comboRechercheTalibe = new JComboBox<>();
        btnRechercher        = new JButton("Rechercher");

        panel.add(new JLabel("Talibe :"));
        panel.add(comboRechercheTalibe);
        panel.add(btnRechercher);

        UiThemeManager.appliquerPanelSecondaire(panel);
        UiThemeManager.appliquerBouton(btnRechercher);
        UiThemeManager.appliquerComboBox(comboRechercheTalibe);

        btnRechercher.addActionListener(e -> {
            Talibe t = (Talibe) comboRechercheTalibe.getSelectedItem();
            String matricule = t != null ? t.getMatricule() : "";
            afficherResultats(controller.rechercherParTalibe(matricule));
        });

        return panel;
    }

    // ──────────────────────────────────────────
    //  TABLEAU
    // ──────────────────────────────────────────
    private JScrollPane creerPanneauTableau() {
        String[] colonnes = {"ID", "Talibe", "Sourate", "Nb Versets", "Date Eval.", "Appreciation"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                remplirFormulaireDepuisTableau(table.getSelectedRow());
            }
        });

        return new JScrollPane(table);
    }

    // ──────────────────────────────────────────
    //  UTILITAIRES
    // ──────────────────────────────────────────

    private String getMatriculeSelectionne() {
        Talibe t = (Talibe) comboTalibe.getSelectedItem();
        return t != null ? t.getMatricule() : "";
    }

    public void chargerTableau() {
        afficherResultats(controller.listerTout());
    }

    private void afficherResultats(List<Progression> progressions) {
        tableModel.setRowCount(0);
        for (Progression p : progressions) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getTalibe() != null ? p.getTalibe().toString() : "",
                p.getSourate(),
                p.getNombreVersets(),
                p.getDateEvaluation(),
                p.getAppreciation()
            });
        }
    }

    private void remplirFormulaireDepuisTableau(int row) {
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtSourate.setText(tableModel.getValueAt(row, 2).toString());
        txtNombreVersets.setText(tableModel.getValueAt(row, 3).toString());
        txtDateEvaluation.setText(tableModel.getValueAt(row, 4).toString());
        Object appr = tableModel.getValueAt(row, 5);
        txtAppreciation.setText(appr != null ? appr.toString() : "");
    }

    public void remplirFormulaire(Progression p) {
        txtId.setText(p.getId().toString());
        comboTalibe.setSelectedItem(p.getTalibe());
        txtSourate.setText(p.getSourate());
        txtNombreVersets.setText(String.valueOf(p.getNombreVersets()));
        txtDateEvaluation.setText(p.getDateEvaluation().toString());
        txtAppreciation.setText(p.getAppreciation() != null ? p.getAppreciation() : "");
    }

    public void effacerFormulaire() {
        txtId.setText("");
        txtSourate.setText("");
        txtNombreVersets.setText("");
        txtDateEvaluation.setText("");
        txtAppreciation.setText("");
        if (comboTalibe.getItemCount() > 0) comboTalibe.setSelectedIndex(0);
        if (comboRechercheTalibe.getItemCount() > 0) comboRechercheTalibe.setSelectedIndex(0);
        table.clearSelection();
    }

    private void exporterCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer le fichier CSV");
        fileChooser.setSelectedFile(new java.io.File("progressions.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File fichier = fileChooser.getSelectedFile();
            try (java.io.PrintWriter writer = new java.io.PrintWriter(
                    new java.io.OutputStreamWriter(
                        new java.io.FileOutputStream(fichier),
                        java.nio.charset.StandardCharsets.UTF_8))) {

                writer.println("ID,Talibe,Sourate,Nb Versets,Date Evaluation,Appreciation");
                for (Progression p : controller.listerTout()) {
                    writer.printf("%d,%s,%s,%d,%s,%s%n",
                        p.getId(),
                        p.getTalibe() != null ? p.getTalibe().getMatricule() : "",
                        p.getSourate(),
                        p.getNombreVersets(),
                        p.getDateEvaluation(),
                        p.getAppreciation() != null ? p.getAppreciation() : ""
                    );
                }
                JOptionPane.showMessageDialog(this, "Export CSV reussi : " + fichier.getPath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur export : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}