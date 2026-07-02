package sn.l2gl.hejg.daara.view;

import sn.l2gl.hejg.daara.controller.ProgressionController;
import sn.l2gl.hejg.daara.model.models.Progression;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProgressionView extends JPanel {

    // ── Composants du formulaire ──
    private JTextField txtId;
    private JTextField txtMatriculeTalibe;
    private JTextField txtSourate;
    private JTextField txtNombreVersets;
    private JTextField txtDateEvaluation;
    private JTextField txtAppreciation;

    // ── Boutons ──
    private JButton btnAjouter;
    private JButton btnModifier;
    private JButton btnSupprimer;
    private JButton btnRechercher;
    private JButton btnEffacer;
    private JButton btnExporter;

    // ── Tableau ──
    private JTable table;
    private DefaultTableModel tableModel;

    // ── Controleur ──
    private final ProgressionController controller = new ProgressionController(this);

    public ProgressionView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panneauHaut = new JPanel(new BorderLayout());
        panneauHaut.add(creerPanneauFormulaire(), BorderLayout.CENTER);
        panneauHaut.add(creerPanneauBoutons(), BorderLayout.SOUTH);

        add(panneauHaut, BorderLayout.NORTH);
        add(creerPanneauTableau(), BorderLayout.CENTER);

        chargerTableau();
    }

    // ──────────────────────────────────────────
    //  FORMULAIRE
    // ──────────────────────────────────────────

    private JPanel creerPanneauFormulaire() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Informations Progression"));

        txtId               = new JTextField();
        txtMatriculeTalibe  = new JTextField();
        txtSourate          = new JTextField();
        txtNombreVersets    = new JTextField();
        txtDateEvaluation   = new JTextField();
        txtAppreciation     = new JTextField();

        txtId.setEditable(false);

        panel.add(new JLabel("ID (auto) :"));
        panel.add(txtId);
        panel.add(new JLabel("Matricule Talibe :"));
        panel.add(txtMatriculeTalibe);
        panel.add(new JLabel("Sourate :"));
        panel.add(txtSourate);
        panel.add(new JLabel("Nombre de versets :"));
        panel.add(txtNombreVersets);
        panel.add(new JLabel("Date evaluation (AAAA-MM-JJ) :"));
        panel.add(txtDateEvaluation);
        panel.add(new JLabel("Appreciation :"));
        panel.add(txtAppreciation);

        return panel;
    }

    // ──────────────────────────────────────────
    //  BOUTONS
    // ──────────────────────────────────────────

    private JPanel creerPanneauBoutons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        btnAjouter    = new JButton("Ajouter");
        btnModifier   = new JButton("Modifier");
        btnSupprimer  = new JButton("Supprimer");
        btnRechercher = new JButton("Rechercher");
        btnEffacer    = new JButton("Effacer");
        btnExporter   = new JButton("Exporter CSV");

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnRechercher);
        panel.add(btnEffacer);
        panel.add(btnExporter);

        // ── Listeners ──
        btnAjouter.addActionListener(e -> {
            if (controller.ajouterProgression(
                    txtMatriculeTalibe.getText().trim(),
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
                    txtMatriculeTalibe.getText().trim(),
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

        btnRechercher.addActionListener(e ->
            controller.rechercherParId(txtId.getText().trim())
                .ifPresent(p -> remplirFormulaire(p))
        );

        btnEffacer.addActionListener(e -> effacerFormulaire());

        btnExporter.addActionListener(e -> exporterCSV());

        return panel;
    }

    // ──────────────────────────────────────────
    //  TABLEAU
    // ──────────────────────────────────────────

    private JScrollPane creerPanneauTableau() {
        String[] colonnes = {"ID", "Matricule Talibe", "Sourate", "Nb Versets", "Date Eval.", "Appreciation"};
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
    //  AFFICHAGE (la Vue ne fait QUE afficher)
    // ──────────────────────────────────────────

    public void chargerTableau() {
        tableModel.setRowCount(0);
        for (Progression p : controller.listerTout()) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getTalibe() != null ? p.getTalibe().getMatricule() : "",
                p.getSourate(),
                p.getNombreVersets(),
                p.getDateEvaluation(),
                p.getAppreciation()
            });
        }
    }

    private void remplirFormulaireDepuisTableau(int row) {
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtMatriculeTalibe.setText(tableModel.getValueAt(row, 1).toString());
        txtSourate.setText(tableModel.getValueAt(row, 2).toString());
        txtNombreVersets.setText(tableModel.getValueAt(row, 3).toString());
        txtDateEvaluation.setText(tableModel.getValueAt(row, 4).toString());
        Object appr = tableModel.getValueAt(row, 5);
        txtAppreciation.setText(appr != null ? appr.toString() : "");
    }

    public void remplirFormulaire(Progression p) {
        txtId.setText(p.getId().toString());
        txtMatriculeTalibe.setText(p.getTalibe() != null ? p.getTalibe().getMatricule() : "");
        txtSourate.setText(p.getSourate());
        txtNombreVersets.setText(String.valueOf(p.getNombreVersets()));
        txtDateEvaluation.setText(p.getDateEvaluation().toString());
        txtAppreciation.setText(p.getAppreciation() != null ? p.getAppreciation() : "");
    }

    public void effacerFormulaire() {
        txtId.setText("");
        txtMatriculeTalibe.setText("");
        txtSourate.setText("");
        txtNombreVersets.setText("");
        txtDateEvaluation.setText("");
        txtAppreciation.setText("");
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

                writer.println("ID,Matricule Talibe,Sourate,Nb Versets,Date Evaluation,Appreciation");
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