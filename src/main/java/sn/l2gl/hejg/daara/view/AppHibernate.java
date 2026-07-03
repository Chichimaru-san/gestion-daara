package sn.l2gl.hejg.daara.view;

import sn.l2gl.hejg.daara.controller.TalibeController;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import javax.swing.*;
import java.awt.*;

public class AppHibernate {

    // View (affichées une à la fois comme page centrale)
    private final TalibeView talibeView = new TalibeView();
    private final ClasseView classeView = new ClasseView();

    // Controller (branchent les écouteurs sur les vues, agissent sur les DAO)
    private final TalibeController categorieController = new TalibeController(talibeView);
    
    public AppHibernate() {

        JFrame frame = new JFrame("Daara");
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // fermeture gérée manuellement

//        frame.setJMenuBar(construireMenu(frame));

        // Page d'accueil : la vue des catégories.
        afficherTalibe(frame);
        frame.setVisible(true);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quitter(frame);
            }
        });
    }

    //------------ Page ----------------
    private void afficherTalibe(JFrame frame) {
        categorieController.rafraichir();
        afficherPage(frame, talibeView);
    }

    private void afficherPage(JFrame frame, Component page) {
        frame.getContentPane().removeAll();
        frame.add(page, BorderLayout.CENTER);
        frame.revalidate();
        frame.repaint();
    }
    
    private void quitter(JFrame frame) {
        int confirmation = JOptionPane.showConfirmDialog(frame,
                "Quitter l'application ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;
        HibernateUtil.shutdown();
        frame.dispose();
        System.exit(0);
    }

    /** Lance l'application sur l'Event Dispatch Thread. */
    public static void lancer() {
        SwingUtilities.invokeLater(AppHibernate::new);
    }

    public static void main(String[] args) {
        lancer();
    }
}
