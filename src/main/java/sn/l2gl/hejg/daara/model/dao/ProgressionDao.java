package sn.l2gl.hejg.daara.model.dao;

import sn.l2gl.hejg.daara.exception.ProgressionInvalideException;
import sn.l2gl.hejg.daara.model.models.Progression;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class ProgressionDao {

	private void valider(Progression p) {
		if (p.getSourate() == null || p.getSourate().isBlank()) {
			throw new ProgressionInvalideException("La sourate est obligatoire.");
		}
		if (p.getNombreVersets() < 0) {
			throw new ProgressionInvalideException(
					"Le nombre de versets ne peut pas être négatif. Valeur reçue : " + p.getNombreVersets());
		}
		if (p.getDateEvaluation() == null) {
			throw new ProgressionInvalideException("La date d'évaluation est obligatoire.");
		}
	}

	public void ajouter(Progression progression) {
		valider(progression);
		Transaction tx = null;
		Session session = null;
		try {
			session = HibernateUtil.getSessionFactory().openSession();
			tx = session.beginTransaction();
			session.persist(progression);
			tx.commit();
		} catch (ProgressionInvalideException e) {
			if (tx != null)
				tx.rollback();
			throw e;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			throw new RuntimeException("Erreur lors de l'ajout : " + e.getMessage(), e);
		} finally {
			if (session != null)
				session.close();
		}
	}

	public void modifier(Progression progression) {
		valider(progression);
		Transaction tx = null;
		Session session = null;
		try {
			session = HibernateUtil.getSessionFactory().openSession();
			tx = session.beginTransaction();
			session.merge(progression);
			tx.commit();
		} catch (ProgressionInvalideException e) {
			if (tx != null)
				tx.rollback();
			throw e;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			throw new RuntimeException("Erreur lors de la modification : " + e.getMessage(), e);
		} finally {
			if (session != null)
				session.close();
		}
	}

	public void supprimer(Long id) {
		Transaction tx = null;
		Session session = null;
		try {
			session = HibernateUtil.getSessionFactory().openSession();
			Progression p = session.find(Progression.class, id);
			if (p == null) {
				throw new ProgressionInvalideException("Aucune progression trouvée avec l'id : " + id);
			}
			tx = session.beginTransaction();
			session.remove(p);
			tx.commit();
		} catch (ProgressionInvalideException e) {
			if (tx != null)
				tx.rollback();
			throw e;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			throw new RuntimeException("Erreur lors de la suppression : " + e.getMessage(), e);
		} finally {
			if (session != null)
				session.close();
		}
	}

	public List<Progression> listerTout() {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			return session.createQuery("FROM Progression", Progression.class).list();
		}
	}

	public Optional<Progression> rechercherParId(Long id) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			return Optional.ofNullable(session.get(Progression.class, id));
		}
	}

	// TODO : décommenter quand Talibe sera créé
	public List<Progression> listerParTalibe(String matriculeTalibe) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			return session.createQuery("FROM Progression p WHERE p.talibe.matricule = :mat", Progression.class)
					.setParameter("mat", matriculeTalibe).list();
		}
	}

	public boolean verifierDoublon(String matricule, String sourate, int nombreVersets) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Long count = session
					.createQuery("SELECT COUNT(p) FROM Progression p WHERE p.talibe.matricule = :mat "
							+ "AND p.sourate = :sourate AND p.nombreVersets = :nbVersets", Long.class)
					.setParameter("mat", matricule).setParameter("sourate", sourate)
					.setParameter("nbVersets", nombreVersets).uniqueResult();

			return count != null && count > 0;
		}
	}
}