package sn.l2gl.hejg.daara.hibernate.model.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "talibes")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class Talibe {

    @Id
    @Column(length = 200,unique = true)
    private final String matricule;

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
    @JoinColumn(name = "classe_code")
    Classe classe;
}
