package sn.l2gl.hejg.daara.model.dao;

import sn.l2gl.hejg.daara.model.models.Classe;

import java.util.List;
import java.util.Optional;


public interface Dao<T, ID> {

    /** Insère une nouvelle entité et la retourne. */
    T inserer(T entity);

    /** Recherche une entité par sa clé primaire. */
    Optional<T> trouver(ID id);

    /** Liste toutes les entités. */
    List<T> listerTous();

    /** Met à jour une entité existante. */
    Optional<T>  modifier(T entity);
    
    /** Supprime l'entité identifiée par id. Retourne true si la suppression a eu lieu. */
    boolean supprimer(ID id);

}
