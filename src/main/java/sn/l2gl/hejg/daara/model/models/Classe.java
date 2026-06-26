package sn.l2gl.hejg.daara.model.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "classe")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Classe {
    @Id
    @Column(length = 200,unique = true)
    private String code;

    private String Libelle;
}
