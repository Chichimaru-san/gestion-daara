package sn.l2gl.hejg.daara.model.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.l2gl.hejg.daara.enums.Niveau;

import java.util.List;

@Entity
@Table(name = "classe")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Classe {

    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String code;

    @Column(length = 200, nullable = false)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(length = 200)
    private Niveau niveau;


//    @ManyToOne(fetch = FetchType.LAZY,optional = false)
//    @JoinColumn(name = "maitre_matricule", nullable = false, foreignKey = @ForeignKey(name = "fk_maitre_classe"))
//    private Maitre maitre;

    @OneToMany(mappedBy = "classe", fetch = FetchType.LAZY)
    private List<Talibe> talibe;

    public Classe(String code, String libelle, Niveau niveau) {
        this.code =  code;
        this.libelle = libelle;
        this.niveau = niveau;
    }


//    @Override

//    public String toString() {
//        return "Classe{" +
//                "code=" + code +
//                ", libelle='" + libelle + '\'' +
//                '}';
//    }
}
