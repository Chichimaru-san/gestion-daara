package sn.l2gl.hejg.daara.model.models;

import lombok.*;
import sn.l2gl.hejg.daara.model.models.Classe;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "talibes")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "matricule")
public class Talibe {

    @Id
    @Column(length = 200, unique = true)
    private String matricule;

    @Column(length = 200, nullable = false)
    private String prenom;

    @Column(length = 200, nullable = false)
    private String nom;

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Column(length = 200, name = "nom_tuteur", nullable = false)
    private String nomTuteur;

    @Column(length = 9, name = "telephone_tuteur", nullable = false)
    private String telephoneTuteur;

  //modification de .Lazy par EAGER qui ignifie que Hibernate charge le Maitre en même temps que la Classe
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "classe_code", nullable = false)
    private Classe classe;

    @OneToMany(
            mappedBy = "talibe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Progression> progressions = new ArrayList<>();

    //modifier par gessy
    @Override
    public String toString() {
        return matricule + " - " + prenom + " " + nom;
    }
}