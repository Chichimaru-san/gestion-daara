package sn.l2gl.hejg.daara.view;

import lombok.Getter;
import sn.l2gl.hejg.daara.enums.Niveau;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.view.ui.UiThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
//modification de la classe ClasseView

public class ClasseView extends JPanel {

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Code", "Libelle", "Niveau", "Maitre"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    private final JTextField champRecherche     = new JTextField(20);
    private final JButton boutonChercher        = new JButton("Rechercher");
    private final JButton boutonTout            = new JButton("Tout afficher");

    private final JTextField champCode          = new JTextField(10);
    private final JTextField champLibelle       = new JTextField(20);
    private final JComboBox<Niveau> champNiveau = new JComboBox<>(Niveau.values());
    private final JComboBox<Maitre> champMaitre = new JComboBox<>();

    private final JButton boutonNouveau         = new JButton("Nouveau");
    private final JButton boutonEnregistrer     = new JButton("Enregistrer");
    private final JButton boutonSupprimer       = new JButton("Supprimer");
    private final JButton boutonExporter      = new JButton("Exporter CSV");

    public ClasseView() {
        UiThemeManager.appliquerPanelPrincipal(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireRecherche(),   BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireFormulaire(),  BorderLayout.SOUTH);
    }

    public void chargerMaitres(List<Maitre> maitres) {
        champMaitre.removeAllItems();
        for (Maitre m : maitres) {
            champMaitre.addItem(m);
        }
    }

    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par libelle"));
        panel.add(new JLabel("Libelle :"));
        panel.add(champRecherche);
        panel.add(boutonChercher);
        panel.add(boutonTout);

        UiThemeManager.appliquerPanelSecondaire(panel);
        UiThemeManager.appliquerBouton(boutonChercher);
        UiThemeManager.appliquerBouton(boutonTout);
        UiThemeManager.appliquerChampTexte(champRecherche);

        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(4, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Classe"));
        saisie.add(new JLabel("Code :"));
        saisie.add(champCode);
        saisie.add(new JLabel("Libelle :"));
        saisie.add(champLibelle);
        saisie.add(new JLabel("Niveau :"));
        saisie.add(champNiveau);
        saisie.add(new JLabel("Maitre :"));
        saisie.add(champMaitre);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actions.add(boutonNouveau);
        actions.add(boutonEnregistrer);
        actions.add(boutonSupprimer);
        actions.add(boutonExporter);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(saisie,   BorderLayout.CENTER);
        bas.add(actions,  BorderLayout.SOUTH);

        UiThemeManager.appliquerBouton(boutonNouveau);
        UiThemeManager.appliquerBouton(boutonEnregistrer);
        UiThemeManager.appliquerBouton(boutonSupprimer);
        UiThemeManager.appliquerBouton(boutonExporter);

        UiThemeManager.appliquerPanelSecondaire(saisie);
        UiThemeManager.appliquerPanelSecondaire(actions);

        UiThemeManager.appliquerChampTexte(champCode);
        UiThemeManager.appliquerChampTexte(champLibelle);
        UiThemeManager.appliquerComboBox(champNiveau);
        UiThemeManager.appliquerComboBox(champMaitre);

        return bas;
    }

    public void afficher(List<Classe> classes) {
        modele.setRowCount(0);
        for (Classe c : classes) {
            modele.addRow(new Object[]{
                    c.getCode(),
                    c.getLibelle(),
                    c.getNiveau(),
                    c.getMaitre() != null ? c.getMaitre().getNomComplet() : ""
            });
        }
    }

    public void remplir(Classe c) {
        champCode.setText(c.getCode());
        champCode.setEditable(false);
        champLibelle.setText(c.getLibelle());
        champNiveau.setSelectedItem(c.getNiveau());
        champMaitre.setSelectedItem(c.getMaitre());
    }

    public void reinitialiser() {
        champCode.setText("");
        champCode.setEditable(true);
        champLibelle.setText("");
        champNiveau.setSelectedIndex(0);
        champMaitre.setSelectedIndex(champMaitre.getItemCount() > 0 ? 0 : -1);
        table.clearSelection();
        champCode.requestFocusInWindow();
    }

    public String getCodeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}