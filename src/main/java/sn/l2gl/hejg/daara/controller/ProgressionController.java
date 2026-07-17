package sn.l2gl.hejg.daara.controller;

import com.github.lgooddatepicker.components.DatePicker;
import sn.l2gl.hejg.daara.exception.ProgressionInvalideException;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.dao.ProgressionDao;
import sn.l2gl.hejg.daara.model.dao.TalibeDao;
import sn.l2gl.hejg.daara.model.models.Progression;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.util.HibernateUtil;
import sn.l2gl.hejg.daara.view.ProgressionView;

import org.hibernate.Session;

import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public class ProgressionController {
	private final TalibeDao talibeDao = new TalibeDao();
	private final ProgressionDao dao = new ProgressionDao();
	private final ProgressionView vue;

	public ProgressionController(ProgressionView vue) {
		this.vue = vue;
		vue.chargerTalibes(talibeDao.listerTous());
	}

	public boolean ajouterProgression(String matricule, String sourate, String nombreVersets, DatePicker datePicker,
			String appreciation) {
		try {
			// 1. Validation du format numérique du nombre de versets pour pouvoir vérifier le doublon
			int versets;
			try {
				versets = Integer.parseInt(nombreVersets);
			} catch (NumberFormatException e) {
				throw new ProgressionInvalideException("Le nombre de versets doit être un entier.");
			}

			// 2. Contrôle anti-doublon
			if (dao.verifierDoublon(matricule, sourate, versets)) {
				JOptionPane.showMessageDialog(vue,
						"Ce talibé possède déjà un enregistrement exactement identique pour cette sourate et ce nombre de versets.",
						"Doublon détecté", JOptionPane.WARNING_MESSAGE);
				return false;
			}

			// 3. Construction et insertion si tout est OK (on passe le datePicker)
			Progression p = construire(null, matricule, sourate, nombreVersets, datePicker, appreciation);
			dao.ajouter(p);
			JOptionPane.showMessageDialog(vue, "Progression ajoutée avec succès !");
			return true;
		} catch (ProgressionInvalideException ex) {
			JOptionPane.showMessageDialog(vue, ex.getMessage(), "Erreur validation", JOptionPane.ERROR_MESSAGE);
			return false;
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(vue, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	// ──────────────────────────────────────────
	//  MODIFIER
	// ──────────────────────────────────────────

	public boolean modifierProgression(String id, String matricule, String sourate, String nombreVersets, DatePicker datePicker,
			String appreciation) {
		if (id == null || id.isBlank()) {
			JOptionPane.showMessageDialog(vue, "Sélectionnez une progression dans le tableau.", "Attention",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}
		try {
			int versets;
			try {
				versets = Integer.parseInt(nombreVersets);
			} catch (NumberFormatException e) {
				throw new ProgressionInvalideException("Le nombre de versets doit être un entier.");
			}

			// Pour la modification, on vérifie si un doublon existe DEJA sous un AUTRE id
			try (Session session = HibernateUtil.getSessionFactory().openSession()) {
				Long doublonId = session
						.createQuery("SELECT p.id FROM Progression p WHERE p.talibe.matricule = :mat "
								+ "AND p.sourate = :sourate AND p.nombreVersets = :nbVersets", Long.class)
						.setParameter("mat", matricule).setParameter("sourate", sourate)
						.setParameter("nbVersets", versets).uniqueResult();

				// Si un enregistrement identique existe et que ce n'est pas celui qu'on modifie
				if (doublonId != null && !doublonId.equals(Long.parseLong(id))) {
					JOptionPane.showMessageDialog(vue,
							"Impossible de modifier : une autre ligne possède déjà exactement ces informations pour ce talibé.",
							"Doublon détecté", JOptionPane.WARNING_MESSAGE);
					return false;
				}
			}

			Progression p = construire(Long.parseLong(id), matricule, sourate, nombreVersets, datePicker, appreciation);
			dao.modifier(p);
			JOptionPane.showMessageDialog(vue, "Progression modifiée avec succès !");
			return true;
		} catch (ProgressionInvalideException ex) {
			JOptionPane.showMessageDialog(vue, ex.getMessage(), "Erreur validation", JOptionPane.ERROR_MESSAGE);
			return false;
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(vue, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	public boolean supprimerProgression(String id) {
		if (id == null || id.isBlank()) {
			JOptionPane.showMessageDialog(vue, "Sélectionnez une progression dans le tableau.", "Attention",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}
		int confirmation = JOptionPane.showConfirmDialog(vue, "Voulez-vous vraiment supprimer cette progression ?",
				"Confirmation", JOptionPane.YES_NO_OPTION);
		if (confirmation != JOptionPane.YES_OPTION)
			return false;

		try {
			dao.supprimer(Long.parseLong(id));
			JOptionPane.showMessageDialog(vue, "Progression supprimée !");
			return true;
		} catch (SuppressionImpossibleException ex) {
			JOptionPane.showMessageDialog(vue, ex.getMessage(), "Suppression impossible", JOptionPane.ERROR_MESSAGE);
			return false;
		} catch (ProgressionInvalideException ex) {
			JOptionPane.showMessageDialog(vue, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	public List<Progression> rechercherParTalibe(String matricule) {
		if (matricule == null || matricule.isBlank()) {
			JOptionPane.showMessageDialog(vue, "Sélectionnez un talibé.", "Attention", JOptionPane.WARNING_MESSAGE);
			return List.of();
		}
		List<Progression> resultats = dao.listerParTalibe(matricule);
		if (resultats.isEmpty()) {
			JOptionPane.showMessageDialog(vue, "Aucune progression trouvée pour ce talibé.", "Info",
					JOptionPane.INFORMATION_MESSAGE);
		}
		return resultats;
	}

	public List<Progression> listerTout() {
		return dao.listerTout();
	}

	private Progression construire(Long id, String matricule, String sourate, String nombreVersets, DatePicker datePicker,
			String appreciation) {
		if (matricule == null || matricule.isBlank()) {
			throw new ProgressionInvalideException("Le matricule du talibé est obligatoire.");
		}

		Talibe talibe;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			talibe = session.find(Talibe.class, matricule);
		}
		if (talibe == null) {
			throw new ProgressionInvalideException("Aucun talibé trouvé avec le matricule : " + matricule);
		}

		if (sourate == null || sourate.isBlank()) {
			throw new ProgressionInvalideException("La sourate est obligatoire.");
		}
		if (sourate.matches("^[0-9\\-+.,]+$")) {
			throw new ProgressionInvalideException("La sourate doit être un nom, pas un nombre (ex : Al-Baqara).");
		}

		int versets;
		try {
			versets = Integer.parseInt(nombreVersets);
		} catch (NumberFormatException e) {
			throw new ProgressionInvalideException("Le nombre de versets doit être un entier.");
		}
		if (versets <= 0) {
			throw new ProgressionInvalideException("Le nombre de versets doit être supérieur à 0.");
		}

		// ── Validation de la date via le DatePicker ──
		if (datePicker == null || datePicker.getDate() == null) {
			throw new ProgressionInvalideException("La date d'évaluation est obligatoire.");
		}
		
		LocalDate dateEval = datePicker.getDate();

		// Contrôle : pas de date dans le passé (aujourd'hui ou futur uniquement)
		if (dateEval.isBefore(LocalDate.now())) {
			throw new ProgressionInvalideException("La date d'évaluation ne peut pas être passée. Elle doit être fixée à aujourd'hui ou à une date future.");
		}

		if (appreciation == null || appreciation.isBlank()) {
			throw new ProgressionInvalideException("L'appréciation est obligatoire.");
		}
		if (appreciation.matches("^[0-9\\-+.,]+$")) {
			throw new ProgressionInvalideException(
					"L'appréciation doit être un texte, pas un nombre (ex : Bien, Excellent).");
		}
		return new Progression(id, talibe, sourate, versets, dateEval, appreciation);
	}
}