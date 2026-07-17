package sn.l2gl.hejg.daara;

import sn.l2gl.hejg.daara.controller.MaitreControler;
import sn.l2gl.hejg.daara.controller.ClasseController;
import sn.l2gl.hejg.daara.controller.TalibeController;
import sn.l2gl.hejg.daara.util.HibernateUtil;
import sn.l2gl.hejg.daara.view.MaitreView;
import sn.l2gl.hejg.daara.view.ClasseView;
import sn.l2gl.hejg.daara.view.TalibeView;
import sn.l2gl.hejg.daara.view.ProgressionView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Main {

    // ── Palette de couleurs ──
    private static final Color BLEU_FONCE    = new Color(10, 50, 90);
    private static final Color BLEU_MOYEN    = new Color(40, 115, 185);
    private static final Color BLANC         = Color.WHITE;
    private static final Color GRIS_CLAIR    = new Color(245, 247, 250);
    private static final Color GRIS_TEXTE    = new Color(100, 110, 120);
    private static final Color VERT_STATUT   = new Color(130, 245, 160);
    private static final Color BORDURE       = new Color(218, 224, 233);

    public static void main(String[] args) {

        // 1. Initialisation de Hibernate
        try {
            HibernateUtil.getSessionFactory();
            System.out.println("Connexion Hibernate OK !");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Erreur de connexion a la base de donnees :\n" + e.getMessage(),
                "Erreur Hibernate", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Theme Swing natif uniquement
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3. Lancement de l'interface Swing
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Gestion Daara");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1100, 750);
            frame.setLocationRelativeTo(null);

            // ── Header avec degrade ──
            JPanel headerPanel = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gp = new GradientPaint(
                        0, 0, BLEU_FONCE,
                        getWidth(), 0, BLEU_MOYEN
                    );
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            headerPanel.setPreferredSize(new Dimension(frame.getWidth(), 85)); // Légèrement agrandi pour le logo (85px)
            headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

            // Chargement et redimensionnement du logo
            ImageIcon logoIcon = null;
            try {
                // Charge le fichier "logo.png" (ou change l'extension ici si c'est .jpg, .jpeg, etc.)
                URL imgURL = Main.class.getResource("/logo/logo.png"); 
                if (imgURL != null) {
                    ImageIcon tempIcon = new ImageIcon(imgURL);
                    // Redimensionne à 55x55 pixels pour un rendu propre dans le header
                    Image scaledImg = tempIcon.getImage().getScaledInstance(55, 55, Image.SCALE_SMOOTH);
                    logoIcon = new ImageIcon(scaledImg);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger le logo : " + e.getMessage());
            }

            // Panel pour aligner le logo et les textes du titre à gauche
            JPanel logoAndTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
            logoAndTextPanel.setOpaque(false);

            if (logoIcon != null) {
                JLabel logoLabel = new JLabel(logoIcon);
                logoAndTextPanel.add(logoLabel);
            }

            JLabel titre = new JLabel("DAARA HEJG", SwingConstants.LEFT);
            titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
            titre.setForeground(BLANC);

            JLabel sousTitre = new JLabel(
                "Plateforme de Suivi de Memorisation du Saint Coran",
                SwingConstants.LEFT);
            sousTitre.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            sousTitre.setForeground(new Color(220, 235, 255));

            JPanel textHeader = new JPanel(new GridLayout(2, 1));
            textHeader.setOpaque(false);
            textHeader.add(titre);
            textHeader.add(sousTitre);
            
            logoAndTextPanel.add(textHeader);
            headerPanel.add(logoAndTextPanel, BorderLayout.WEST);

            JLabel connectionBadge = new JLabel("● CONNECTE A HIBERNATE",
                SwingConstants.RIGHT);
            connectionBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
            connectionBadge.setForeground(VERT_STATUT);
            connectionBadge.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            headerPanel.add(connectionBadge, BorderLayout.EAST);

            frame.add(headerPanel, BorderLayout.NORTH);

            // ── Onglets ──
            JTabbedPane onglets = new JTabbedPane();
            onglets.setFont(new Font("Segoe UI", Font.BOLD, 13));
            onglets.setBackground(GRIS_CLAIR);

            // ── Créer les vues d'abord ──
            MaitreView maitreView           = new MaitreView();
            ClasseView classeView           = new ClasseView();
            TalibeView talibeView           = new TalibeView();
            ProgressionView progressionView = new ProgressionView();

            // ── Créer les contrôleurs qui branchent les listeners ──
            new sn.l2gl.hejg.daara.controller.MaitreControler(maitreView);
            new sn.l2gl.hejg.daara.controller.ClasseController(classeView);
            new sn.l2gl.hejg.daara.controller.TalibeController(talibeView);

            // ── Ajouter les vues aux onglets ──
            // On passe l'objet 'onglets' pour permettre la redirection depuis l'accueil
            onglets.addTab("Accueil",     creerPanneauAccueil(onglets));
            onglets.addTab("Maitre",      maitreView);
            onglets.addTab("Classe",      classeView);
            onglets.addTab("Talibe",      talibeView);
            onglets.addTab("Progression", null, progressionView, "Gerer les progressions");

            onglets.setSelectedIndex(0);

            frame.add(onglets, BorderLayout.CENTER);

            // ── Footer ──
            JPanel statusPanel = new JPanel(new BorderLayout());
            statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDURE),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)));
            statusPanel.setBackground(GRIS_CLAIR);

            JLabel leftStatus = new JLabel(
                "Gestion Daara L2 GL  |  Session : Administrateur");
            leftStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            leftStatus.setForeground(GRIS_TEXTE);

            String dateStr = new SimpleDateFormat("dd MMMM yyyy").format(new Date());
            JLabel rightStatus = new JLabel("Date : " + dateStr);
            rightStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
            rightStatus.setForeground(BLEU_FONCE);

            statusPanel.add(leftStatus, BorderLayout.WEST);
            statusPanel.add(rightStatus, BorderLayout.EAST);

            frame.add(statusPanel, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }

    // ── Page d'accueil ──
    private static JPanel creerPanneauAccueil(JTabbedPane onglets) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BLANC);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(GRIS_CLAIR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDURE, 1, true),
            BorderFactory.createEmptyBorder(40, 60, 40, 60)));

        JLabel iconLabel = new JLabel("☪", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 64));
        iconLabel.setForeground(BLEU_FONCE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titreLabel = new JLabel("Bienvenue dans Gestion Daara",
            SwingConstants.CENTER);
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titreLabel.setForeground(BLEU_FONCE);
        titreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(
            "<html><center>"
            + "Application de gestion d'une ecole coranique (Daara).<br><br>"
            + "Cliquez sur un onglet ci-dessus ou sur un module ci-dessous pour y acceder."
            + "</center></html>",
            SwingConstants.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(GRIS_TEXTE);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── 4 cartes modules ──
        JPanel modulesPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        modulesPanel.setOpaque(false);
        modulesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        modulesPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // On associe chaque carte à son index d'onglet (1: Maitre, 2: Classe, 3: Talibe, 4: Progression)
        modulesPanel.add(creerCarteModule("Maitre",
            "Gestion des enseignants coraniques",
            new Color(40, 115, 185), onglets, 1));
            
        modulesPanel.add(creerCarteModule("Classe",
            "Gestion des groupes d'apprentissage",
            new Color(46, 139, 87), onglets, 2));
            
        modulesPanel.add(creerCarteModule("Talibe",
            "Gestion des eleves inscrits",
            new Color(147, 112, 219), onglets, 3));
            
        modulesPanel.add(creerCarteModule("Progression",
            "Suivi de memorisation du Coran",
            BLEU_FONCE, onglets, 4));

        // ── Separateur ──
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(400, 1));
        sep.setForeground(BORDURE);

        // ── Infos equipe ──
        JLabel equipeLabel = new JLabel(
            "<html><center><font color='#888888'>"
            + "Projet L2 GL  |  Groupe : Eunice, Hashley, Jean, Gessy"
            + "</font></center></html>",
            SwingConstants.CENTER);
        equipeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        equipeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(titreLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(descLabel);
        card.add(modulesPanel);
        card.add(sep);
        card.add(Box.createVerticalStrut(10));
        card.add(equipeLabel);

        panel.add(card);
        return panel;
    }

    private static JPanel creerCarteModule(String nom, String description,
                                           Color couleur, JTabbedPane onglets, int tabIndex) {
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(couleur, 2, true),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)));

        JLabel nomLabel = new JLabel(nom, SwingConstants.CENTER);
        nomLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nomLabel.setForeground(couleur);
        nomLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(
            "<html><center>" + description + "</center></html>",
            SwingConstants.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(GRIS_TEXTE);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        carte.add(nomLabel);
        carte.add(Box.createVerticalStrut(8));
        carte.add(descLabel);

        // Rendre la carte interactive
        carte.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        carte.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Change d'onglet actif dans le JTabbedPane principal
                onglets.setSelectedIndex(tabIndex);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // Effet survol : Bordure plus épaisse, ajustement de l'empty border pour éviter que la carte ne bouge
                carte.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(couleur, 3, true),
                    BorderFactory.createEmptyBorder(14, 19, 14, 19)));
                carte.setBackground(new Color(252, 253, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Retour à l'état initial
                carte.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(couleur, 2, true),
                    BorderFactory.createEmptyBorder(15, 20, 15, 20)));
                carte.setBackground(BLANC);
            }
        });

        return carte;
    }
}