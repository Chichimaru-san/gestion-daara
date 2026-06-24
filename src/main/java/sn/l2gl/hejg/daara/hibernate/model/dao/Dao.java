package sn.l2gl.hejg.daara.model.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interface générique DAO imposée par le projet.
 *
 * @param <T>  Le type de l'entité (Maitre, Classe, Talibe, Progression)
 * @param <ID> Le type de la clé primaire (String pour Maitre/Classe/Talibe, Long pour Progression)
 */
public interface Dao<T, ID> {

    /** Insère une nouvelle entité en base. Retourne l'entité persistée. */
    T inserer(T entity);

    /** Recherche unique par clé primaire. Retourne Optional.empty() si absent. */
    Optional<T> trouver(ID id);

    /** Retourne la liste complète de tous les enregistrements. */
    List<T> listerTous();

    /** Met à jour une entité existante. Retourne Optional.empty() si introuvable. */
    Optional<T> modifier(T entity);

    /** Supprime l'entité identifiée par son id. Retourne true si supprimé. */
    boolean supprimer(ID id);
}
