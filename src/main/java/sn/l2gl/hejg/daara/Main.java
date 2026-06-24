package sn.l2gl.hejg.daara;

import sn.l2gl.hejg.daara.view.ProgressionView;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // Initialise Hibernate au démarrage
        try {
            HibernateUtil.getSessionFactory();
            System.out.println("Connexion Hibernate OK !");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Erreur de connexion à la base de données :\n" + e.getMessage(),
                "Erreur Hibernate", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Lance l'interface Swing
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Gestion Daara");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null); // centré à l'écran
            frame.add(new ProgressionView());
            frame.setVisible(true);
        });
    }
}