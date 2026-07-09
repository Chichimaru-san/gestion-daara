package sn.l2gl.hejg.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.hejg.daara.exception.ClasseDejaExistantException;//modification sur l'import mal fait des trois exceptions
import sn.l2gl.hejg.daara.exception.ClasseIntrouvableException;
import sn.l2gl.hejg.daara.exception.SuppressionImpossibleException;
import sn.l2gl.hejg.daara.model.models.Classe;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ClasseDao implements Dao<Classe,String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Classe inserer(Classe entite) {
        if (trouver(entite.getCode()).isPresent()) {
            throw new ClasseDejaExistantException(entite.getCode());
        }
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entite); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
            return entite;
        }
    }


    @Override
    public Optional<Classe> trouver(String code) {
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
        if (trouver(entite.getCode()).isEmpty()){
            throw new ClasseIntrouvableException(entite.getCode());
        }
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction(); // démarre la transaction
            Classe classe = session.merge(entite); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(classe);
        }
    }
    
    /*
     * modifcation par gessy
     * remplacement de la methode NombreTalibes par ce qui suit
     */
    public long NombreTalibes(Classe entite) {
        if (trouver(entite.getCode()).isEmpty()) {
            throw new ClasseIntrouvableException(entite.getCode());
        }
        // Compter via une requete HQL avec une session ouverte
        try (Session session = ouvrir()) {
            return session.createQuery(
                "select count(t) from Talibe t where t.classe.code = :code",
                Long.class)
                .setParameter("code", entite.getCode())
                .uniqueResult();
        }
    }

    @Override
    public Optional<Boolean> supprimer(String code) {
        if (trouver(code).isEmpty()) {
            throw new ClasseIntrouvableException(code);
        }
        if (trouver(code).isPresent()) {
            return trouver(code).map(entite -> {
                if (NombreTalibes(entite) > 0) {
                    throw new SuppressionImpossibleException(entite.getCode());
                }
                try (Session session = ouvrir()) {
                    Classe classe = session.find(Classe.class, code); // récupère l'entité à supprimer
                    if (classe == null) {
                        return false; // rien à supprimer : le code n'existe pas
                    }
                    Transaction tx = session.beginTransaction(); // démarre la transaction
                    session.remove(classe); // marque l'entité pour suppression
                    tx.commit(); // valide la suppression en base
                    return true;
                }
            });
        }
        return Optional.of(false);
    }

    public List<Classe> rechercherParLibellle(String libelle) throws ClasseIntrouvableException {  // par critère
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Classe c where lower(c.libelle) like lower(:n) order by c.libelle",
                            Classe.class)
                    .setParameter("n", "%" + libelle + "%").list();
        }catch (ClasseIntrouvableException e){
            throw new ClasseIntrouvableException(e.getMessage());
        }
    }

}


