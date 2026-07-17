package sn.l2gl.hejg.daara.view;

import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.view.ui.UiThemeManager;

import lombok.Getter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

@Getter
public class MaitreView extends JPanel {

    /* ── Modèle de table (colonnes : matricule, NomComplet, Téléphone) ── */
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matricule", "Nom Complet", "Téléphone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    /* ── Composants de la table ── */
    private final JTable table = new JTable(modele);

    /* ── Champs du formulaire ── */
    private final JTextField champMatricule  = new JTextField(20);
    private final JTextField champNomComplet = new JTextField(20);
    private final JTextField champTelephone  = new JTextField(9);

    /* ── Boutons ── */
    private final JButton boutonChercher  = new JButton("Rechercher");
    private final JButton boutonModifier  = new JButton("Modifier");
    private final JButton boutonAjouter   = new JButton("Ajouter");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter  = new JButton("Exporter CSV");

    /* ── Barre de recherche ── */
    private final JTextField champRecherche  = new JTextField(20);


    public MaitreView() {
        UiThemeManager.appliquerPanelPrincipal(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


        add(creerPanneauTable(), BorderLayout.CENTER);


        add(creerFormulaire(), BorderLayout.SOUTH);
    }


    private JPanel creerPanneauTable() {
        JPanel panneauRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panneauRecherche.setBorder(BorderFactory.createTitledBorder("Rechercher par nom"));
        panneauRecherche.add(new JLabel("Recherche :"));
        panneauRecherche.add(champRecherche);
        panneauRecherche.add(boutonChercher);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel panneau = new JPanel(new BorderLayout(5, 5));
        panneau.add(panneauRecherche, BorderLayout.NORTH);
        panneau.add(new JScrollPane(table), BorderLayout.CENTER);

        UiThemeManager.appliquerPanelSecondaire(panneauRecherche);
        UiThemeManager.appliquerBouton(boutonChercher);
        UiThemeManager.appliquerChampTexte(champRecherche);

        return panneau;
    }

    /* ── Formulaire de saisie ── */
    private JPanel creerFormulaire() {

        JPanel saisie = new JPanel(new GridLayout(3, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Détail Maître"));

        saisie.add(new JLabel("Matricule :"));
        saisie.add(champMatricule);

        saisie.add(new JLabel("Nom Complet :"));
        saisie.add(champNomComplet);

        saisie.add(new JLabel("Téléphone :"));
        saisie.add(champTelephone);


        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actions.add(boutonAjouter);
        actions.add(boutonModifier);
        actions.add(boutonSupprimer);
        actions.add(boutonExporter);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.add(saisie, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.SOUTH);

        UiThemeManager.appliquerBouton(boutonAjouter);
        UiThemeManager.appliquerBouton(boutonModifier);
        UiThemeManager.appliquerBouton(boutonSupprimer);
        UiThemeManager.appliquerBouton(boutonExporter);

        UiThemeManager.appliquerPanelSecondaire(saisie);
        UiThemeManager.appliquerPanelSecondaire(actions);

        UiThemeManager.appliquerChampTexte(champMatricule);
        UiThemeManager.appliquerChampTexte(champNomComplet);
        UiThemeManager.appliquerChampTexte(champTelephone);

        return bas;
    }



    public void afficher(List<Maitre> maitres) {
        modele.setRowCount(0);
        for (Maitre m : maitres) {
            modele.addRow(new Object[]{
                    m.getMatricule(),
                    m.getNomComplet(),
                    m.getTelephone()
            });
        }
    }
    
    //modifier par gessy
    public void remplir(Maitre m) {
        champMatricule.setText(m.getMatricule());
        champMatricule.setEditable(false);
        champNomComplet.setText(m.getNomComplet());
        champTelephone.setText(m.getTelephone() != null ? m.getTelephone() : "");
    }

    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champNomComplet.setText("");
        champTelephone.setText("");
        champRecherche.setText("");
        table.clearSelection();
        champMatricule.requestFocusInWindow();
    }
}