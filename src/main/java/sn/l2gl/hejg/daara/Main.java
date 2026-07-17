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
import java.util.HashMap;
import java.util.Map;

public class Main {

	// ── Palette de couleurs harmonisée ──
	private static final Color BLEU_FONCE = new Color(10, 50, 90);
	private static final Color BLEU_MOYEN = new Color(40, 115, 185);
	private static final Color BLANC = Color.WHITE;
	private static final Color GRIS_CLAIR = new Color(245, 247, 250);
	private static final Color GRIS_TEXTE = new Color(100, 110, 120);
	private static final Color VERT_STATUT = new Color(130, 245, 160);
	private static final Color BORDURE = new Color(218, 224, 233);

	// Pour la gestion dynamique de la Sidebar
	private static CardLayout cardLayout;
	private static JPanel conteneurPrincipal;
	private static final Map<String, JPanel> boutonsSidebar = new HashMap<>();

	public static void main(String[] args) {

		// 1. Initialisation de Hibernate
		try {
			HibernateUtil.getSessionFactory();
			System.out.println("Connexion Hibernate OK !");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erreur de connexion a la base de donnees :\n" + e.getMessage(),
					"Erreur Hibernate", JOptionPane.ERROR_MESSAGE);
			return;
		}

		// 2. Theme Swing natif
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}

		// 3. Lancement de l'interface
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Gestion Daara");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setSize(1250, 800); // Légèrement élargi pour accueillir proprement la sidebar
			frame.setLocationRelativeTo(null);

			// ── Header avec dégradé ──
			JPanel headerPanel = new JPanel(new BorderLayout()) {
				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);
					Graphics2D g2d = (Graphics2D) g;
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					GradientPaint gp = new GradientPaint(0, 0, BLEU_FONCE, getWidth(), 0, BLEU_MOYEN);
					g2d.setPaint(gp);
					g2d.fillRect(0, 0, getWidth(), getHeight());
				}
			};
			headerPanel.setPreferredSize(new Dimension(frame.getWidth(), 85));
			headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

			// Chargement du logo
			ImageIcon logoIcon = null;
			try {
				URL imgURL = Main.class.getResource("/logo/logo.png");
				if (imgURL != null) {
					ImageIcon tempIcon = new ImageIcon(imgURL);
					Image scaledImg = tempIcon.getImage().getScaledInstance(55, 55, Image.SCALE_SMOOTH);
					logoIcon = new ImageIcon(scaledImg);
				}
			} catch (Exception e) {
				System.err.println("Impossible de charger le logo : " + e.getMessage());
			}

			JPanel logoAndTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
			logoAndTextPanel.setOpaque(false);

			if (logoIcon != null) {
				logoAndTextPanel.add(new JLabel(logoIcon));
			}

			JLabel titre = new JLabel("DAARA HEJG", SwingConstants.LEFT);
			titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
			titre.setForeground(BLANC);

			JLabel sousTitre = new JLabel("Plateforme de Suivi de Memorisation du Saint Coran", SwingConstants.LEFT);
			sousTitre.setFont(new Font("Segoe UI", Font.ITALIC, 11));
			sousTitre.setForeground(new Color(220, 235, 255));

			JPanel textHeader = new JPanel(new GridLayout(2, 1));
			textHeader.setOpaque(false);
			textHeader.add(titre);
			textHeader.add(sousTitre);

			logoAndTextPanel.add(textHeader);
			headerPanel.add(logoAndTextPanel, BorderLayout.WEST);

			JLabel connectionBadge = new JLabel("● CONNECTE A HIBERNATE", SwingConstants.RIGHT);
			connectionBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
			connectionBadge.setForeground(VERT_STATUT);
			connectionBadge.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
			headerPanel.add(connectionBadge, BorderLayout.EAST);

			frame.add(headerPanel, BorderLayout.NORTH);

			// ── Vues et Contrôleurs ──
			MaitreView maitreView = new MaitreView();
			ClasseView classeView = new ClasseView();
			TalibeView talibeView = new TalibeView();
			ProgressionView progressionView = new ProgressionView();

			new MaitreControler(maitreView);
			new ClasseController(classeView);
			new TalibeController(talibeView);

			// ── Zone Centrale dynamique (CardLayout) ──
			cardLayout = new CardLayout();
			conteneurPrincipal = new JPanel(cardLayout);

			conteneurPrincipal.add(creerPanneauAccueil(), "Accueil");
			conteneurPrincipal.add(maitreView, "Maitre");
			conteneurPrincipal.add(classeView, "Classe");
			conteneurPrincipal.add(talibeView, "Talibe");
			conteneurPrincipal.add(progressionView, "Progression");

			frame.add(conteneurPrincipal, BorderLayout.CENTER);

			// ── Création et Ajout de la Sidebar (Gauche) ──
			frame.add(creerSidebar(), BorderLayout.WEST);

			// ── Footer ──
			JPanel statusPanel = new JPanel(new BorderLayout());
			statusPanel
					.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDURE),
							BorderFactory.createEmptyBorder(6, 15, 6, 15)));
			statusPanel.setBackground(GRIS_CLAIR);

			JLabel leftStatus = new JLabel("Gestion Daara L2 GL  |  Session : Administrateur");
			leftStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
			leftStatus.setForeground(GRIS_TEXTE);

			String dateStr = new SimpleDateFormat("dd MMMM yyyy").format(new Date());
			JLabel rightStatus = new JLabel("Date : " + dateStr);
			rightStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
			rightStatus.setForeground(BLEU_FONCE);

			statusPanel.add(leftStatus, BorderLayout.WEST);
			statusPanel.add(rightStatus, BorderLayout.EAST);

			frame.add(statusPanel, BorderLayout.SOUTH);

			// Sélectionner l'accueil par défaut au démarrage
			changerVue("Accueil");

			frame.setVisible(true);
		});
	}

	// ── Construction de la Sidebar ──
	private static JPanel creerSidebar() {
		JPanel sidebar = new JPanel();
		sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
		sidebar.setBackground(BLEU_FONCE);
		sidebar.setPreferredSize(new Dimension(220, 0));
		sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDURE));

		sidebar.add(Box.createVerticalStrut(15));

		// Assure-toi que les noms des fichiers (3ème paramètre) correspondent
		// exactement à tes images téléchargées
		sidebar.add(creerElementSidebar("Accueil", "Accueil", "home.png"));
		sidebar.add(Box.createVerticalStrut(5));
		sidebar.add(creerElementSidebar("Maitre", "Maîtres", "teacher.png"));
		sidebar.add(Box.createVerticalStrut(5));
		sidebar.add(creerElementSidebar("Classe", "Classes", "class.png"));
		sidebar.add(Box.createVerticalStrut(5));
		sidebar.add(creerElementSidebar("Talibe", "Talibés", "student.png"));
		sidebar.add(Box.createVerticalStrut(5));
		sidebar.add(creerElementSidebar("Progression", "Progression", "chart.png"));

		return sidebar;
	}

	// ── Composant Bouton de la Sidebar ──
	private static JPanel creerElementSidebar(String nomVue, String texte, String nomIcone) {
		JPanel item = new JPanel(new BorderLayout());
		item.setMaximumSize(new Dimension(200, 45));
		item.setPreferredSize(new Dimension(200, 45));
		item.setBackground(BLEU_FONCE);
		item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		// Panel interne pour aligner horizontalement [ Icône + Texte ]
		JPanel contentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		contentPanel.setOpaque(false);

		// Bloc magique qui va chercher l'image dans src/main/resources/logo/
		try {
			URL imgURL = Main.class.getResource("/logo/" + nomIcone);
			if (imgURL != null) {
				ImageIcon tempIcon = new ImageIcon(imgURL);
				// Redimensionnement automatique en 18x18 pixels pour que ce soit très propre
				Image scaledImg = tempIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
				JLabel iconLabel = new JLabel(new ImageIcon(scaledImg));
				contentPanel.add(iconLabel);
			} else {
				// Si le fichier est mal nommé ou introuvable, on laisse un espace vide pour ne
				// pas décaler le texte
				contentPanel.add(Box.createHorizontalStrut(18));
				System.err.println("Icône introuvable : /logo/" + nomIcone);
			}
		} catch (Exception e) {
			contentPanel.add(Box.createHorizontalStrut(18));
		}

		JLabel label = new JLabel(texte);
		label.setFont(new Font("Segoe UI", Font.BOLD, 14));
		label.setForeground(new Color(210, 225, 245));
		contentPanel.add(label);

		item.add(contentPanel, BorderLayout.WEST);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 0, 0));

		item.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				changerVue(nomVue);
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				if (!item.getBackground().equals(BLEU_MOYEN)) {
					item.setBackground(new Color(25, 75, 125));
					label.setForeground(BLANC);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (!item.getBackground().equals(BLEU_MOYEN)) {
					item.setBackground(BLEU_FONCE);
					label.setForeground(new Color(210, 225, 245));
				}
			}
		});

		boutonsSidebar.put(nomVue, item);
		return item;
	}

	// ── Basculer entre les menus (CardLayout + Style bouton actif) ──
	private static void changerVue(String nomVue) {
		cardLayout.show(conteneurPrincipal, nomVue);

		// Réinitialise les couleurs et gère le sous-panneau contentPanel
		boutonsSidebar.forEach((nom, panel) -> {
			// Récupère le contentPanel (le composant à l'index 0 du bouton)
			JPanel contentPanel = (JPanel) panel.getComponent(0);

			// Dans le contentPanel, le JLabel du texte est le DERNIER composant
			JLabel labelText = (JLabel) contentPanel.getComponent(contentPanel.getComponentCount() - 1);

			if (nom.equals(nomVue)) {
				panel.setBackground(BLEU_MOYEN);
				labelText.setForeground(BLANC);
			} else {
				panel.setBackground(BLEU_FONCE);
				labelText.setForeground(new Color(210, 225, 245));
			}
		});
	}

	// ── Page d'accueil adaptée à la Sidebar ──
	private static JPanel creerPanneauAccueil() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBackground(BLANC);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(GRIS_CLAIR);
		card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE, 1, true),
				BorderFactory.createEmptyBorder(30, 45, 30, 45)));

		JLabel iconLabel = new JLabel("☪", SwingConstants.CENTER);
		iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 64));
		iconLabel.setForeground(BLEU_FONCE);
		iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel titreLabel = new JLabel("Bienvenue dans Gestion Daara", SwingConstants.CENTER);
		titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
		titreLabel.setForeground(BLEU_FONCE);
		titreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel descLabel = new JLabel("<html><center>" + "Application de gestion d'une école coranique (Daara).<br><br>"
				+ "Utilisez le menu latéral gauche pour naviguer à travers les différents modules."
				+ "</center></html>", SwingConstants.CENTER);
		descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		descLabel.setForeground(GRIS_TEXTE);
		descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// ── Cartes d'accès rapide sur l'accueil ──
		JPanel modulesPanel = new JPanel(new GridLayout(2, 2, 15, 15));
		modulesPanel.setOpaque(false);
		modulesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
		modulesPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

		modulesPanel.add(creerCarteModule("Maitre", "Gestion des enseignants coraniques", new Color(40, 115, 185)));
		modulesPanel.add(creerCarteModule("Classe", "Gestion des groupes d'apprentissage", new Color(46, 139, 87)));
		modulesPanel.add(creerCarteModule("Talibe", "Gestion des élèves inscrits", new Color(147, 112, 219)));
		modulesPanel.add(creerCarteModule("Progression", "Suivi de mémorisation du Coran", BLEU_FONCE));

		JSeparator sep = new JSeparator();
		sep.setMaximumSize(new Dimension(400, 1));
		sep.setForeground(BORDURE);

		JLabel equipeLabel = new JLabel(
				"<html><center><font color='#888888'>Projet L2 GL  |  Groupe : Eunice, Hashley, Jean, Gessy</font></center></html>",
				SwingConstants.CENTER);
		equipeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
		equipeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		card.add(iconLabel);
		card.add(Box.createVerticalStrut(10));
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

	private static JPanel creerCarteModule(String nomVue, String description, Color couleur) {
		JPanel carte = new JPanel();
		carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
		carte.setBackground(BLANC);
		carte.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(couleur, 2, true),
				BorderFactory.createEmptyBorder(15, 20, 15, 20)));

		JLabel nomLabel = new JLabel(nomVue, SwingConstants.CENTER);
		nomLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
		nomLabel.setForeground(couleur);
		nomLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>", SwingConstants.CENTER);
		descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		descLabel.setForeground(GRIS_TEXTE);
		descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		carte.add(nomLabel);
		carte.add(Box.createVerticalStrut(8));
		carte.add(descLabel);

		carte.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		carte.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				changerVue(nomVue); // Redirection synchronisée avec la sidebar
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				carte.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(couleur, 3, true),
						BorderFactory.createEmptyBorder(14, 19, 14, 19)));
				carte.setBackground(new Color(252, 253, 255));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				carte.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(couleur, 2, true),
						BorderFactory.createEmptyBorder(15, 20, 15, 20)));
				carte.setBackground(BLANC);
			}
		});

		return carte;
	}
}