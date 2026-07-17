package sn.l2gl.hejg.daara.controller;

import sn.l2gl.hejg.daara.exception.MaitreDejaExistantException;
import sn.l2gl.hejg.daara.exception.MaitreIntrouvableException;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.dao.MaitreDao;
import sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.util.CsvExporter;
import sn.l2gl.hejg.daara.view.MaitreView;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MaitreControler {

	private final MaitreDao dao = new MaitreDao();
	private final MaitreView vue;
	private Maitre enCours; // null = création, sinon = modification

	public MaitreControler(MaitreView vue) {
		this.vue = vue;
		vue.getBoutonChercher().addActionListener(e -> rechercher());
		vue.getBoutonAjouter().addActionListener(e -> enregistrer());// modifier par
		vue.getBoutonModifier().addActionListener(e -> enregistrer());// gessy
		vue.getBoutonSupprimer().addActionListener(e -> supprimer());
		vue.getBoutonExporter().addActionListener(e -> exporter());

		vue.getTable().getSelectionModel().addListSelectionListener(this::selectionnerLigne);

		rafraichir();
	}

	private void rafraichir() {
		vue.afficher(dao.listerTous());
		vue.reinitialiser();
		enCours = null;
	}

	private void rechercher() {
		String critere = vue.getChampRecherche().getText().trim();
		if (critere.isEmpty()) {
			rafraichir();
			return;
		}

		vue.afficher(dao.rechercherParNom(critere));
	}

	private void selectionnerLigne(ListSelectionEvent evt) {
		if (evt.getValueIsAdjusting())
			return;
		int ligne = vue.getTable().getSelectedRow();
		if (ligne < 0)
			return;

		String matricule = (String) vue.getModele().getValueAt(ligne, 0);
		//modifier par gessy	
		dao.trouver(matricule).ifPresentOrElse(m -> {
			enCours = m;
			vue.remplir(m); // ← correct
		}, () -> afficherErreur("Maitre introuvable en base : " + matricule));
	}

	private void preparer() {
		enCours = null;
		vue.reinitialiser();
	}

	private void enregistrer() {
		String matricule = vue.getChampMatricule().getText().trim();
		String nomComplet = vue.getChampNomComplet().getText().trim();
		String telephone = vue.getChampTelephone().getText().trim();

		// ── Validation de présence ──
		if (matricule.isEmpty()) {
			afficherAvertissement("Le matricule est obligatoire.");
			vue.getChampMatricule().requestFocusInWindow();
			return;
		}
		if (nomComplet.isEmpty()) {
			afficherAvertissement("Le nom complet est obligatoire.");
			vue.getChampNomComplet().requestFocusInWindow();
			return;
		}
		if (telephone.isEmpty()) {
			afficherAvertissement("Le téléphone est obligatoire.");
			vue.getChampTelephone().requestFocusInWindow();
			return;
		}

		// ── CONTRÔLES SUR LE NOM COMPLET ──
		
		// 1. Longueur minimale (au moins 3 caractères pour éviter les initiales ou erreurs de frappe)
		if (nomComplet.length() < 3) {
			afficherAvertissement("Le nom complet doit contenir au moins 3 caractères.");
			vue.getChampNomComplet().requestFocusInWindow();
			return;
		}

		// 2. Anti-numérique (évite de mettre un matricule ou des nombres à la place du nom)
		if (nomComplet.matches("^[0-9\\-+., ]+$")) {
			afficherAvertissement("Le nom complet ne peut pas être composé uniquement de chiffres ou de symboles.");
			vue.getChampNomComplet().requestFocusInWindow();
			return;
		}

		// 3. Caractères autorisés (Lettres avec accents, espaces, tirets et apostrophes uniquement)
		if (!nomComplet.matches("^[a-zA-Z áàâäãåçéèêëíìîïñóòôöõúùûüýÿæœÁÀÂÄÃÅÇÉÈÊËÍÌÎÏÑÓÒÔÖÕÚÙÛÜÝŸÆŒ\\-' ]+$")) {
			afficherAvertissement("Le nom complet contient des caractères invalides (pas de @, #, $, %, etc.).");
			vue.getChampNomComplet().requestFocusInWindow();
			return;
		}

		// ── Validation du Téléphone ──
		if (!telephone.matches("\\d{9,15}")) {
			afficherAvertissement("Le téléphone doit contenir uniquement des chiffres (9 à 15 caractères).");
			vue.getChampTelephone().requestFocusInWindow();
			return;
		}

		// ── Enregistrement ou Modification ──
		if (enCours == null) {
			Maitre nouveau = new Maitre(matricule, nomComplet, telephone, null);
			try {
				dao.inserer(nouveau);
				afficherInfo("Maître « " + nomComplet + " » ajouté avec succès.");
			} catch (MaitreDejaExistantException ex) {
				afficherErreur("Le matricule « " + matricule + " » est déjà utilisé.");
				return;
			}
		} else {
			enCours.setNomComplet(nomComplet);
			enCours.setTelephone(telephone);
			try {
				dao.modifier(enCours); 
				afficherInfo("Maître « " + nomComplet + " » modifié avec succès.");
			} catch (MaitreIntrouvableException ex) {
				afficherErreur("Maître introuvable : " + ex.getMessage());
				return;
			}
		}
		rafraichir();
	}

	// modifier par gessy
	private void supprimer() {
		if (enCours == null) {
			afficherAvertissement("Selectionnez d'abord un maitre dans la liste.");
			return;
		}

		int rep = JOptionPane.showConfirmDialog(vue, "Supprimer le maitre " + enCours.getNomComplet() + " ?",
				"Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (rep != JOptionPane.YES_OPTION)
			return;

		try {
			dao.supprimer(enCours.getMatricule());
			afficherInfo("Maitre supprime avec succes.");
			rafraichir();
		} catch (MaitreIntrouvableException ex) {
			afficherErreur("Maitre introuvable : " + ex.getMessage());
		} catch (SuppressionImpossibleException ex) {
			afficherErreur("Suppression impossible :\n" + ex.getMessage());
		}
	}

	// exporter
	private void exporter() {
		int nbLignes = vue.getModele().getRowCount();
		if (nbLignes == 0) {
			afficherAvertissement("Aucune donnée à exporter.");
			return;
		}

		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Enregistrer le CSV des Maîtres");
		chooser.setSelectedFile(new File("maitres.csv"));

		if (chooser.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION)
			return;

		File fichier = chooser.getSelectedFile();
		if (!fichier.getName().toLowerCase().endsWith(".csv"))
			fichier = new File(fichier.getAbsolutePath() + ".csv");

		String[] entetes = { "matricule", "nomComplet", "telephone" };
		List<String[]> lignes = new ArrayList<>();
		for (int i = 0; i < nbLignes; i++) {
			lignes.add(new String[] { valOuVide(vue.getModele().getValueAt(i, 0)),
					valOuVide(vue.getModele().getValueAt(i, 1)), valOuVide(vue.getModele().getValueAt(i, 2)) });
		}

		try {
			CsvExporter.exporter(fichier, entetes, lignes);
			afficherInfo("Export réussi :\n" + fichier.getAbsolutePath());
		} catch (IOException ex) {
			afficherErreur("Erreur lors de l'export : " + ex.getMessage());
		}
	}

	private String valOuVide(Object val) {
		return val == null ? "" : val.toString();
	}

	private void afficherInfo(String msg) {
		JOptionPane.showMessageDialog(vue, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
	}

	private void afficherAvertissement(String msg) {
		JOptionPane.showMessageDialog(vue, msg, "Avertissement", JOptionPane.WARNING_MESSAGE);
	}

	private void afficherErreur(String msg) {
		JOptionPane.showMessageDialog(vue, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
	}
}