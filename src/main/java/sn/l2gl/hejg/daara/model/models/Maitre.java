package sn.l2gl.hejg.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "maitres")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
/*
 modifcation de la classe maitre sur @NoArgsConstructor(force = true)
 ajouter d'un toString pour permetre l'affichage dans la classe ClasseView
 */
public class Maitre {

    @Id
    @Column(length = 200, unique = true)
    private String matricule;

    @Column(length = 200, name = "nom_complet")
    private String nomComplet;

    @Column(length = 9, name = "telephone")
    private String telephone;

    @OneToMany(mappedBy = "maitre", fetch = FetchType.LAZY)
    private List<Classe> classes;

    @Override
    public String toString() {
        return matricule + " - " + nomComplet;
    }
}