package sn.l2gl.hejg.daara.view;

import com.github.lgooddatepicker.components.DatePicker;
import lombok.Getter;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.view.ui.UiThemeManager;
import sn.l2gl.hejg.daara.view.ui.components.CustomBorder;

import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

@Getter
public class TalibeView extends JPanel {
    
    private final DefaultTableModel modele = new DefaultTableModel(new String[]{
            "Matricule", "Prenom", "Nom", "Date Naissance", "Classe", "Niveau", "Tuteur", "Telephone Tuteur"
    }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele); 

    // Recherche - Composants
    private final JTextField champRechercheNom = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Formulaire - field
    private final JTextField champMatricule = new JTextField(10);
    private final JTextField champPrenom = new JTextField(20);
    private final JTextField champNom = new JTextField(20);
    private final JTextField champTuteur = new JTextField(20);
    private final JTextField champTelephoneTuteur = new JTextField(20);

    // Formulaire - button
    private final JButton boutonEffacer = new JButton("Effacer");
    private final JButton boutonEnregistrer = new JButton("Enregistrer"); 
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter"); 

    // Formulaire - comboBox
    private final JComboBox<Classe> comboClasse = new JComboBox<>();

    // Formulaire - Datepicker
    private final DatePicker champDateNaissance = new DatePicker();

    public void chargerClasse(List<Classe> classes){
        comboClasse.removeAllItems();
        for (Classe c : classes){
            comboClasse.addItem(c);
        }
    }

    public TalibeView() {
        UiThemeManager.appliquerPanelPrincipal(this);
        champDateNaissance.getSettings().setFormatForDatesCommonEra("dd/MM/yyyy");
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(construireRecherche(), BorderLayout.NORTH); 
        add(new JScrollPane(table), BorderLayout.CENTER); 
        add(construireFormulaire(), BorderLayout.SOUTH); 
    }

    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(new CustomBorder("Recherche par nom"));
        panel.add(new JLabel("Nom :"));
        panel.add(champRechercheNom);
        panel.add(boutonChercher);
        panel.add(boutonTout);

        UiThemeManager.appliquerPanelSecondaire(panel);
        UiThemeManager.appliquerBouton(boutonChercher);
        UiThemeManager.appliquerChampTexte(champRechercheNom);
        UiThemeManager.appliquerBouton(boutonTout);

        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(7, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Talibe"));
        saisie.add(new JLabel("Matricule :"));
        saisie.add(champMatricule);
        saisie.add(new JLabel("Prenom :"));
        saisie.add(champPrenom);
        saisie.add(new JLabel("Nom :"));
        saisie.add(champNom);
        saisie.add(new JLabel("Date Naissance :"));
        saisie.add(champDateNaissance);
        saisie.add(new JLabel("Classe :"));
        saisie.add(comboClasse);
        saisie.add(new JLabel("Nom Tuteur :"));
        saisie.add(champTuteur);
        saisie.add(new JLabel("Telephone Tuteur :"));
        saisie.add(champTelephoneTuteur);

        // ── Alignement modifié : FlowLayout.CENTER pour centrer les boutons ──
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.add(boutonEffacer);
        actions.add(boutonEnregistrer);
        actions.add(boutonSupprimer);
        actions.add(boutonExporter);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(saisie, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.SOUTH);

        UiThemeManager.appliquerBouton(boutonEffacer);
        UiThemeManager.appliquerBouton(boutonEnregistrer);
        UiThemeManager.appliquerBouton(boutonSupprimer);
        UiThemeManager.appliquerBouton(boutonExporter);

        UiThemeManager.appliquerPanelSecondaire(saisie);
        UiThemeManager.appliquerPanelSecondaire(actions);

        UiThemeManager.appliquerChampTexte(champMatricule);
        UiThemeManager.appliquerChampTexte(champNom);
        UiThemeManager.appliquerChampTexte(champPrenom);
        UiThemeManager.appliquerChampTexte(champTuteur);
        UiThemeManager.appliquerChampTexte(champTelephoneTuteur);

        UiThemeManager.appliquerDatePicker(champDateNaissance);
        UiThemeManager.appliquerComboBox(comboClasse);
        return bas;
    }

    public void afficher(List<Talibe> talibes) {
        modele.setRowCount(0);
        for (Talibe t : talibes) {
            modele.addRow(new Object[]{
                    t.getMatricule(),
                    t.getPrenom(),
                    t.getNom(),
                    t.getDateNaissance(),
                    t.getClasse() != null ? t.getClasse().getLibelle() : "",
                    t.getClasse() != null ? t.getClasse().getNiveau() : "",
                    t.getNomTuteur(),
                    t.getTelephoneTuteur()
            });
        }
    }

    public void remplir(Talibe t) {
        champMatricule.setText(t.getMatricule());
        champMatricule.setEditable(false); 
        champPrenom.setText(t.getPrenom());
        champNom.setText(t.getNom());
        champDateNaissance.setDate(t.getDateNaissance());
        comboClasse.setSelectedItem(t.getClasse());
        champTuteur.setText(t.getNomTuteur());
        champTelephoneTuteur.setText(t.getTelephoneTuteur());
    }

    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champPrenom.setText("");
        champNom.setText("");
        champDateNaissance.clear();
        comboClasse.setSelectedIndex(-1);
        champTuteur.setText("");
        champTelephoneTuteur.setText("");
        table.clearSelection();
        champMatricule.requestFocusInWindow();
    }

    public String getMatriculeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}