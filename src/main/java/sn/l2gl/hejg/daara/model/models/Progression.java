package sn.l2gl.hejg.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "progressions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Progression {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// TODO : décommenter quand Talibe sera créé
	@ManyToOne(optional = false)
	@JoinColumn(name = "talibe_matricule")
	private Talibe talibe;

	@Column(nullable = false)
	private String sourate;

	@Column(nullable = false)
	private int nombreVersets;

	@Column(nullable = false)
	private LocalDate dateEvaluation;

	private String appreciation;
}