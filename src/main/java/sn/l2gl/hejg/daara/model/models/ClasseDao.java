package sn.l2gl.hejg.daara.model.models;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.hejg.daara.model.dao.Dao;

import java.util.List;
import java.util.Optional;

public class ClasseDao implements Dao<Classe,Long> {

    private Session ouvrir() {
        return sn.l2gl.hejg.daara.hibernate.util.HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Classe inserer(Classe entite) {
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entite); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
            return entite;
        }
    }


    @Override
    public Optional<Classe> trouver(Long code) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Classe.class, code)); // find peut renvoyer null -> encapsulé dans un Optional
        }
    }

    @Override
    public List<Classe> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Classe order by code", Classe.class).list(); // requête HQL récupérant toutes les catégories triées
        }
    }


    @Override
    public Optional<Classe> modifier(Classe entite) {
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction(); // démarre la transaction
            Classe classe = session.merge(entite); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(entite);
        }
    }

    @Override
    public boolean supprimer(Long code) {
        try (Session session = ouvrir()) {
            Classe classe = session.find(Classe.class, code); // récupère l'entité à supprimer
            if (classe == null) {
                return false; // rien à supprimer : la catégorie n'existe pas
            }
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.remove(classe); // marque l'entité pour suppression
            tx.commit(); // valide la suppression en base
            return true;
        }
    }
}
