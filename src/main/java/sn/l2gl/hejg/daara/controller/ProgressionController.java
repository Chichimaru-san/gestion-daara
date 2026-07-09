package sn.l2gl.hejg.daara.controller;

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
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ProgressionController {
	private final TalibeDao talibeDao = new TalibeDao();
    private final ProgressionDao dao = new ProgressionDao();
    private final ProgressionView vue;

    public ProgressionController(ProgressionView vue) {
        this.vue = vue;
        vue.chargerTalibes(talibeDao.listerTous());
    }

    // ──────────────────────────────────────────
    //  AJOUTER
    // ──────────────────────────────────────────

    public boolean ajouterProgression(String matricule, String sourate,
                                       String nombreVersets, String date,
                                       String appreciation) {
        try {
            Progression p = construire(null, matricule, sourate, nombreVersets, date, appreciation);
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

    public boolean modifierProgression(String id, String matricule, String sourate,
                                        String nombreVersets, String date,
                                        String appreciation) {
        if (id == null || id.isBlank()) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez une progression dans le tableau.",
                "Attention", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Progression p = construire(Long.parseLong(id), matricule, sourate, nombreVersets, date, appreciation);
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

    // ──────────────────────────────────────────
    //  SUPPRIMER
    // ──────────────────────────────────────────

    public boolean supprimerProgression(String id) {
        if (id == null || id.isBlank()) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez une progression dans le tableau.",
                "Attention", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
            "Voulez-vous vraiment supprimer cette progression ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return false;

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

    // ──────────────────────────────────────────
    //  RECHERCHER
    // ──────────────────────────────────────────

    public Optional<Progression> rechercherParId(String id) {
        if (id == null || id.isBlank()) {
            JOptionPane.showMessageDialog(vue, "Entrez un ID à rechercher.",
                "Attention", JOptionPane.WARNING_MESSAGE);
            return Optional.empty();
        }
        try {
            Optional<Progression> result = dao.rechercherParId(Long.parseLong(id));
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(vue, "Aucune progression trouvée.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            }
            return result;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vue, "L'ID doit être un nombre entier.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return Optional.empty();
        }
    }

    // ──────────────────────────────────────────
    //  LISTER TOUT
    // ──────────────────────────────────────────

    public List<Progression> listerTout() {
        return dao.listerTout();
    }

    // ──────────────────────────────────────────
    //  CONSTRUCTION OBJET (logique métier)
    // ──────────────────────────────────────────

    private Progression construire(Long id, String matricule, String sourate,
                                    String nombreVersets, String date,
                                    String appreciation) {
        if (matricule == null || matricule.isBlank()) {
            throw new ProgressionInvalideException("Le matricule du talibé est obligatoire.");
        }

        // Charger le Talibé depuis la BDD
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

        LocalDate dateEval;
        try {
            dateEval = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new ProgressionInvalideException("Format de date invalide. Utilisez AAAA-MM-JJ.");
        }

        return new Progression(id, talibe, sourate, versets, dateEval,
            appreciation == null ? "" : appreciation);
    }
}