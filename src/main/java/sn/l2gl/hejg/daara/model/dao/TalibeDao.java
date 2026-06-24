package sn.l2gl.hejg.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.hejg.daara.model.models.Talibe
import sn.l2gl.hejg.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class TalibeDao implements Dao<Talibe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Talibe inserer(Talibe entity) {
        try (Session session = ouvrir()) {
            Transaction transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
        }
        return entity;
    }

    @Override
    public Optional<Talibe> trouver(String matricule) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Talibe.class, matricule));
        }
    }

    @Override
    public List<Talibe> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Talibe order by matricule", Talibe.class).list();
        }
    }

    @Override
    public Optional<Talibe> modifier(Talibe entity) {
        try (Session session = ouvrir()) {
            Transaction transaction = session.beginTransaction();
            Talibe talibe = session.merge(entity);
            transaction.commit();
            return Optional.of(talibe);
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        try (Session session = ouvrir()) {
            Transaction transaction = session.beginTransaction();
            Talibe talibeASupprimer = session.find(Talibe.class, matricule);
            if (talibeASupprimer == null) {
                return false;
            }
            session.remove(talibeASupprimer);
            transaction.commit();
            return true;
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
}
