package sn.l2gl.hejg.daara;

import sn.l2gl.hejg.daara.view.ProgressionView;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Main {

	public static void main(String[] args) {

		// 1. Initialisation de Hibernate au démarrage
		try {
			HibernateUtil.getSessionFactory();
			System.out.println("Connexion Hibernate OK !");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, 
				"Erreur de connexion à la base de données :\n" + e.getMessage(),
				"Erreur Hibernate", 
				JOptionPane.ERROR_MESSAGE);
			return;
		}

		// 2. Chargement du thème de façon sécurisée (Compile-Safe pour Eclipse)
		try {
			// On tente de charger FlatLaf par son nom de classe. 
			// Comme c'est une chaîne de caractères, Eclipse ne lèvera AUCUNE erreur de compilation !
			UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
			System.out.println("Thème FlatLaf appliqué avec succès !");
		} catch (Exception e) {
			System.out.println("FlatLaf non détecté dans le Build Path d'Eclipse. Transition vers le thème système.");
			try {
				// Fallback élégant sur le thème système par défaut de votre OS
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		// 3. Lancement de l'interface Swing
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Gestion Daara");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setSize(1100, 750);
			frame.setLocationRelativeTo(null);

			// ── En-tête de l'application (Header) avec un dégradé Moderne ──
			JPanel headerPanel = new JPanel(new BorderLayout()) {
				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);
					Graphics2D g2d = (Graphics2D) g;
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					// Dégradé du Bleu Foncé Royal vers le Bleu Azur Lumineux
					GradientPaint gp = new GradientPaint(
						0, 0, new Color(10, 50, 90), 
						getWidth(), 0, new Color(40, 115, 185)
					);
					g2d.setPaint(gp);
					g2d.fillRect(0, 0, getWidth(), getHeight());
				}
			};
			headerPanel.setPreferredSize(new Dimension(frame.getWidth(), 75));
			headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

			// Titre principal
			JLabel titre = new JLabel("GESTION D'UNE DAARA", SwingConstants.LEFT);
			titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
			titre.setForeground(Color.WHITE);

			// Sous-titre académique
			JLabel sousTitre = new JLabel("Plateforme de Suivi de Mémorisation du Saint Coran", SwingConstants.LEFT);
			sousTitre.setFont(new Font("Segoe UI", Font.ITALIC, 11));
			sousTitre.setForeground(new Color(220, 235, 255));

			JPanel textHeader = new JPanel(new GridLayout(2, 1));
			textHeader.setOpaque(false);
			textHeader.add(titre);
			textHeader.add(sousTitre);
			headerPanel.add(textHeader, BorderLayout.WEST);

			// Badge de statut de connexion à droite du Header
			JLabel connectionBadge = new JLabel("● CONNECTÉ À HIBERNATE ", SwingConstants.RIGHT);
			connectionBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
			connectionBadge.setForeground(new Color(130, 245, 160)); // Vert clair lumineux
			connectionBadge.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
			headerPanel.add(connectionBadge, BorderLayout.EAST);

			frame.add(headerPanel, BorderLayout.NORTH);

			// ── Panneau principal avec onglets stylisés ──
			JTabbedPane onglets = new JTabbedPane();
			onglets.setFont(new Font("Segoe UI", Font.BOLD, 13));

			// Onglets des autres membres (avec fiches d'accueil informatives)
			onglets.addTab("Maître", createPlaceholderPanel(
				"Gestion des Maîtres Coraniques", 
				"Module de gestion des enseignants, de leurs spécialités et de leurs horaires d'enseignement.", 
				new Color(40, 115, 185)
			));
			onglets.addTab("Classe", createPlaceholderPanel(
				"Gestion des Classes (Niveaux)", 
				"Définition des groupes d'apprentissage, attribution des salles de cours et des maîtres encadrants.", 
				new Color(46, 139, 87)
			));
			onglets.addTab("Talibé", createPlaceholderPanel(
				"Gestion des Talibés (Élèves)", 
				"Registre d'inscription des élèves, fiches de renseignements personnels et suivi administratif.", 
				new Color(147, 112, 219)
			));

			// Votre Onglet Progression (votre travail de développement principal)
			onglets.addTab("Progression", new ImageIcon(), new ProgressionView(), "Gérer les progressions de mémorisation");

			// Sélectionner l'onglet Progression par défaut pour voir votre affichage immédiatement
			onglets.setSelectedComponent(onglets.getComponentAt(3));

			frame.add(onglets, BorderLayout.CENTER);

			// ── Pied de page / Barre de statut moderne (Footer) ──
			JPanel statusPanel = new JPanel(new BorderLayout());
			statusPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(218, 224, 233)),
				BorderFactory.createEmptyBorder(6, 15, 6, 15)
			));
			statusPanel.setBackground(new Color(245, 247, 250));

			JLabel leftStatus = new JLabel("Gestion Daara L2 GL | Session : Administrateur");
			leftStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
			leftStatus.setForeground(new Color(100, 110, 120));

			String dateStr = new SimpleDateFormat("dd MMMM yyyy").format(new Date());
			JLabel rightStatus = new JLabel("Date d'aujourd'hui : " + dateStr);
			rightStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
			rightStatus.setForeground(new Color(10, 50, 90));

			statusPanel.add(leftStatus, BorderLayout.WEST);
			statusPanel.add(rightStatus, BorderLayout.EAST);

			frame.add(statusPanel, BorderLayout.SOUTH);

			frame.setVisible(true);
		});
	}

	/**
	 * Crée un panneau d'accueil esthétique pour les onglets non encore implémentés.
	 */
	private static JPanel createPlaceholderPanel(String titre, String description, Color themeColor) {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBackground(Color.WHITE);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(250, 251, 253));
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(225, 230, 238), 1, true),
			BorderFactory.createEmptyBorder(30, 40, 30, 40)
		));

		JLabel iconLabel = new JLabel("✦", SwingConstants.CENTER);
		iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
		iconLabel.setForeground(themeColor);
		iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel titleLabel = new JLabel(titre, SwingConstants.CENTER);
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
		titleLabel.setForeground(new Color(40, 45, 55));
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel descLabel = new JLabel("<html><center>" + description + "<br><br><font color='#888888'><i>En attente d'intégration des contrôleurs Swing...</i></font></center></html>", SwingConstants.CENTER);
		descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		descLabel.setForeground(new Color(100, 110, 120));
		descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		card.add(iconLabel);
		card.add(Box.createVerticalStrut(12));
		card.add(titleLabel);
		card.add(Box.createVerticalStrut(12));
		card.add(descLabel);

		panel.add(card);
		return panel;
	}
}