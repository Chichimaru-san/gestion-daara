package  sn.l2gl.hejg.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.hejg.daara.exception.MaitreDejaExistantException;
import sn.l2gl.hejg.daara.exception.MaitreIntrouvableException;
import  sn.l2gl.hejg.daara.model.models.Maitre;
import sn.l2gl.hejg.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;


public class MaitreDao implements Dao<Maitre, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Maitre inserer(Maitre entity) {
        // ajouter l'exception
        if(trouver(entity.getMatricule()).isPresent())
            throw  new MaitreDejaExistantException(entity.getMatricule());
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();//demarrage
            session.persist((entity));
            tx.commit(); //valide la transaction
            return entity;
        }
    }

    @Override
    public Optional<Maitre> trouver(String matricule) {
        try (Session session = ouvrir()) {// liste les maitre par code
            return Optional.ofNullable(session.find(Maitre.class, matricule));
        }


    }

    @Override
    public List<Maitre> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Maitre order by matricule", Maitre.class).list();
        }
    }

    @Override
    public Optional<Maitre> modifier(Maitre entity) {
        // exception
        if(!trouver(entity.getMatricule()).isPresent())
            throw new MaitreIntrouvableException(entity.getMatricule());
        try (Session session = ouvrir()) {
            Transaction modifierMaitre = session.beginTransaction();
            Maitre maitre = session.merge(entity);
            modifierMaitre.commit();
            return Optional.of(maitre);

        }

    }
    
    //modification par gessy
    @Override
    public Optional<Boolean> supprimer(String matricule) {
        try (Session session = ouvrir()) {
            Maitre maitreSupprimer = session.find(Maitre.class, matricule);
            if (maitreSupprimer == null) {
                throw new MaitreIntrouvableException(matricule);
            }
            Transaction tx = session.beginTransaction();
            session.remove(maitreSupprimer);
            tx.commit();
            return Optional.of(true);
        }
    }
    
    public List<Maitre> rechercherParNom(String nom){
        try(Session session = ouvrir()){
        	//modifier par gessy
        	return session.createQuery(
        		    "from Maitre m where lower(m.nomComplet) like lower(:nom) order by m.matricule",
        		    Maitre.class)
        		    .setParameter("nom", "%" + nom + "%")  // ← "nom" avec n minuscule
        		    .list();
        }
    }

}





