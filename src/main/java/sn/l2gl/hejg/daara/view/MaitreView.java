package sn.l2gl.hejg.daara.view;
 import sn.l2gl.hejg.daara.model.models.Maitre;


 import lombok.Getter;
 import javax.swing.*;
 import javax.swing.table.DefaultTableModel;
 import java.awt.*;
 import java.util.List;

 @Getter
public class MaitreView extends JPanel{
     private final DefaultTableModel modele = new DefaultTableModel(new String []{"matricule","NomComplet"},0 ){
      @Override
         public boolean isCellEditable (int row ,int colum){
           return false;
      }
     };
     //les champs,les buttons ,formulaire
     private final JTable table = new JTable(modele);

     private final JTextField champMatricule = new JTextField(200);
     private final JTextField champNomComplet = new JTextField(200);
     private final JTextField champTelephone = new JTextField(9);

     private final JButton boutonChercher = new JButton("Rechercher");
     private final JButton boutonModifier = new JButton("Modifier");
     private final JButton boutonAjouter = new JButton("Ajouter");
     private final JButton boutonSupprimer = new JButton("Supprimer");
     private final JButton boutonExporter = new JButton("Exporter CSV");

     public MaitreView (){
         setLayout(new BorderLayout(10,10));
         setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
          add(new JScrollPane(table),BorderLayout.NORTH);
         add(creerFormulaire(), BorderLayout.SOUTH);


     }

     private JPanel creerFormulaire() {
         JPanel saisie = new JPanel(new GridLayout(2, 2, 10, 8));
         saisie.setBorder(BorderFactory.createTitledBorder("Catégorie"));
         saisie.add(new JLabel("Matricule :"));
         saisie.add(champMatricule);
         saisie.add(new JLabel("NomComplet :"));
         saisie.add(champNomComplet);
         saisie.add(new JLabel("Telephone :"));
         saisie.add(champTelephone);


         JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

         actions.add(boutonExporter);
         actions.add(boutonSupprimer);

         JPanel bas = new JPanel(new BorderLayout());
         bas.add(saisie, BorderLayout.CENTER);
         bas.add(actions, BorderLayout.SOUTH);
         return bas;
     }

     public void afficher(List<Maitre> maitre) {
         modele.setRowCount(0);
         for (Maitre m : maitre) {
             modele.addRow(new Object[]{m.getMatricule(), m.getNomComplet(),m.getTelephone()});
         }
     }
     public void remplir(Maitre m) {
         champTelephone.setText(m.getMatricule());
         champMatricule.setEditable(false); // le code est la clé primaire : non modifiable
         champNomComplet.setText(m.getNomComplet());
     }
     public void reinitialiser() {
         champTelephone.setText("");
         champMatricule.setEditable(true);
         champNomComplet.setText("");
         table.clearSelection();
          champMatricule.requestFocusInWindow();
     }



 }

