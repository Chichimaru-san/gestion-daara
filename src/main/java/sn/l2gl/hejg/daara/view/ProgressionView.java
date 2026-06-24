package sn.l2gl.hejg.daara.view;

import sn.l2gl.hejg.daara.model.models.Progression;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.model.dao.ProgressionDao;
import sn.l2gl.hejg.daara.exception.ProgressionInvalideException;
import sn.l2gl.hejg.daara.util.HibernateUtil;  // ← ajouter
import org.hibernate.Session;                    // ← ajouter

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

    // ── DAO ──
    private final ProgressionDao progressionDao = new ProgressionDao();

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
    
    //  FORMULAIRE

    private JPanel creerPanneauFormulaire() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Informations Progression"));

        txtId               = new JTextField();
        txtMatriculeTalibe  = new JTextField();
        txtSourate          = new JTextField();
        txtNombreVersets    = new JTextField();
        txtDateEvaluation   = new JTextField();
        txtAppreciation     = new JTextField();

        txtId.setEditable(false); // ID auto-généré, non modifiable

        panel.add(new JLabel("ID (auto) :"));
        panel.add(txtId);
        panel.add(new JLabel("Matricule Talibé :"));
        panel.add(txtMatriculeTalibe);
        panel.add(new JLabel("Sourate :"));
        panel.add(txtSourate);
        panel.add(new JLabel("Nombre de versets :"));
        panel.add(txtNombreVersets);
        panel.add(new JLabel("Date évaluation (AAAA-MM-JJ) :"));
        panel.add(txtDateEvaluation);
        panel.add(new JLabel("Appréciation :"));
        panel.add(txtAppreciation);

        return panel;
    }

    //  BOUTONS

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
        btnAjouter.addActionListener(e -> ajouterProgression());
        btnModifier.addActionListener(e -> modifierProgression());
        btnSupprimer.addActionListener(e -> supprimerProgression());
        btnRechercher.addActionListener(e -> rechercherProgression());
        btnEffacer.addActionListener(e -> effacerFormulaire());
        btnExporter.addActionListener(e -> exporterCSV());

        return panel;
    }

    //  TABLEAU

    private JScrollPane creerPanneauTableau() {
        String[] colonnes = {"ID", "Matricule Talibé", "Sourate", "Nb Versets", "Date Éval.", "Appréciation"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tableau non éditable directement
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Clic sur une ligne → remplit le formulaire
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                remplirFormulaireDepuisTableau(table.getSelectedRow());
            }
        });

        return new JScrollPane(table);
    }

    //  ACTIONS

    private void ajouterProgression() {
        try {
            Progression p = construireDepuisFormulaire();
            progressionDao.ajouter(p);
            JOptionPane.showMessageDialog(this, "Progression ajoutée avec succès !");
            effacerFormulaire();
            chargerTableau();
        } catch (ProgressionInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur validation", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierProgression() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une progression dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Progression p = construireDepuisFormulaire();
            p.setId(Long.parseLong(txtId.getText()));
            progressionDao.modifier(p);
            JOptionPane.showMessageDialog(this, "Progression modifiée avec succès !");
            effacerFormulaire();
            chargerTableau();
        } catch (ProgressionInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur validation", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerProgression() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une progression dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment supprimer cette progression ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                progressionDao.supprimer(Long.parseLong(txtId.getText()));
                JOptionPane.showMessageDialog(this, "Progression supprimée !");
                effacerFormulaire();
                chargerTableau();
            } catch (ProgressionInvalideException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void rechercherProgression() {
        String id = txtId.getText().trim();
        if (id.isBlank()) {
            JOptionPane.showMessageDialog(this, "Entrez un ID à rechercher.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        progressionDao.rechercherParId(Long.parseLong(id)).ifPresentOrElse(
            p -> remplirFormulaire(p),
            () -> JOptionPane.showMessageDialog(this, "Aucune progression trouvée.", "Info", JOptionPane.INFORMATION_MESSAGE)
        );
    }

    private void exporterCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer le fichier CSV");
        fileChooser.setSelectedFile(new java.io.File("progressions.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File fichier = fileChooser.getSelectedFile();
            try (java.io.PrintWriter writer = new java.io.PrintWriter(
                    new java.io.OutputStreamWriter(
                        new java.io.FileOutputStream(fichier), java.nio.charset.StandardCharsets.UTF_8))) {

                writer.println("ID,Matricule Talibé,Sourate,Nb Versets,Date Évaluation,Appréciation");
                for (Progression p : progressionDao.listerTout()) {
                    writer.printf("%d,%s,%s,%d,%s,%s%n",
                        p.getId(),
                        p.getTalibe() != null ? p.getTalibe().getMatricule() : "",
                        p.getSourate(),
                        p.getNombreVersets(),
                        p.getDateEvaluation(),
                        p.getAppreciation() != null ? p.getAppreciation() : ""
                    );
                }
                JOptionPane.showMessageDialog(this, "Export CSV réussi : " + fichier.getPath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur export : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    
    //  UTILITAIRES
    

    private Progression construireDepuisFormulaire() {
        String matricule = txtMatriculeTalibe.getText().trim();
        if (matricule.isBlank()) {
            throw new ProgressionInvalideException("Le matricule du talibé est obligatoire.");
        }

        // Charger le Talibé existant depuis la BDD
        Talibe talibe;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            talibe = session.find(Talibe.class, matricule);
        }
        if (talibe == null) {
            throw new ProgressionInvalideException("Aucun talibé trouvé avec le matricule : " + matricule);
        }

        String sourate = txtSourate.getText().trim();
        int nombreVersets;
        try {
            nombreVersets = Integer.parseInt(txtNombreVersets.getText().trim());
        } catch (NumberFormatException e) {
            throw new ProgressionInvalideException("Le nombre de versets doit être un nombre entier.");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(txtDateEvaluation.getText().trim());
        } catch (DateTimeParseException e) {
            throw new ProgressionInvalideException("Format de date invalide. Utilisez AAAA-MM-JJ.");
        }

        String appreciation = txtAppreciation.getText().trim();

        return new Progression(null, talibe, sourate, nombreVersets, date, appreciation);
    }

    private void chargerTableau() {
        tableModel.setRowCount(0);
        for (Progression p : progressionDao.listerTout()) {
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

    private void remplirFormulaire(Progression p) {
        txtId.setText(p.getId().toString());
        txtMatriculeTalibe.setText(p.getTalibe() != null ? p.getTalibe().getMatricule() : "");
        txtSourate.setText(p.getSourate());
        txtNombreVersets.setText(String.valueOf(p.getNombreVersets()));
        txtDateEvaluation.setText(p.getDateEvaluation().toString());
        txtAppreciation.setText(p.getAppreciation() != null ? p.getAppreciation() : "");
    }

    private void effacerFormulaire() {
        txtId.setText("");
        txtMatriculeTalibe.setText("");
        txtSourate.setText("");
        txtNombreVersets.setText("");
        txtDateEvaluation.setText("");
        txtAppreciation.setText("");
        table.clearSelection();
    }
}