package sn.l2gl.hejg.daara.model.models;
import lombok.*;
import sn.l2gl.hejg.daara.model.models.Classe;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;

@Entity
@Table(name = "talibes")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class Talibe {

    @Id
    @Column(length = 200,unique = true)
    private String matricule;

    @Column(length = 200, name = "nom")
    private String nom;

    @Column(length = 200, name = "prenom")
    private String prenom;


    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(length = 200, name = "nom_tuteur")
    private String nomTuteur;

    @Column(length = 9,name = "telephone_tuteur")
    private String telephoneTuteur;


    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "classe_code", nullable = false )
    private Classe classe;

}
