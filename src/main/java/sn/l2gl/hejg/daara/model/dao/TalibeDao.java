package sn.l2gl.hejg.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.hejg.daara.exception.TalibeDejaExistantException;
import sn.l2gl.hejg.daara.exception.TalibeIntrouvableException;
import sn.l2gl.hejg.daara.model.models.Talibe;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class TalibeDao implements Dao<Talibe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Talibe inserer(Talibe entity) {
        // exception si le mat est retrouvee dans la db
        if (trouver(entity.getMatricule()).isPresent())
            throw new TalibeDejaExistantException(entity.getMatricule());

        // otherwise add entity in db
        Transaction tx = null;
        try (Session session = ouvrir()) {
            tx = session.beginTransaction();
            session.persist(entity); //save
            tx.commit();
            return entity;
        } catch (Exception e){
            if (tx != null)
                tx.rollback();
            throw e;
        }
    }

    @Override
    public Optional<Talibe> trouver(String matricule) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Talibe.class, matricule));
        }
    }

    public Talibe trouverObligatoire(String matricule) {
            return trouver(matricule).orElseThrow(() -> new TalibeIntrouvableException(matricule));
    }

    @Override
    public List<Talibe> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Talibe order by matricule", Talibe.class).list();
        }
    }

    @Override
    public Optional<Talibe> modifier(Talibe entity) {
        Transaction tx = null;
        try (Session session = ouvrir()) {
            // verif existance talibe
            Talibe ancien = session.find(Talibe.class,entity.getMatricule());
            if (ancien == null)
                throw new TalibeIntrouvableException(entity.getMatricule());
            //fusion
            tx = session.beginTransaction();
            Talibe nouveau = session.merge(entity);
            tx.commit();
            return Optional.of(nouveau);
        } catch (Exception e){
            if (tx != null)
                tx.rollback();
            throw e;
            
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        Transaction tx = null;
        try (Session session = ouvrir()) {
            tx = session.beginTransaction();
            Talibe talibeASupprimer = session.find(Talibe.class, matricule);
            // verif existance talibe
            if (talibeASupprimer == null)
                throw new TalibeIntrouvableException(matricule);
            // supp
            session.remove(talibeASupprimer);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            throw e;
        }
    }

    public List<Talibe> rechercherParPrenom(String prenom) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Talibe t where lower(t.prenom) like lower(:prenom) order by t.matricule",
                            Talibe.class
                    )
                    .setParameter("prenom", "%" + prenom + "%")
                    .list();
        }
    }

    public List<Talibe> rechercherParNom(String nom) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Talibe t where lower(t.nom) like lower(:nom) order by t.matricule",
                            Talibe.class
                    )
                    .setParameter("nom", "%" + nom + "%")
                    .list();
        }
    }

    public List<Talibe> listerParClasse(String code){
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Talibe t where lower(t.classe) like lower(:code) order by t.matricule",
                            Talibe.class
                    )
                    .setParameter("code", "%" + code + "%")
                    .list();
        }
    }
}
