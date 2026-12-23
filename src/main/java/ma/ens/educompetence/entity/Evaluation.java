package ma.ens.educompetence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "evaluation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@NamedQuery(
        name = "Evaluation.findResultatsActuels",
        query = "select e from Evaluation e where " + Evaluation.SANS_RESULTAT_PLUS_RECENT)
@NamedQuery(
        name = "Evaluation.findResultatsActuelsParApprenant",
        query = "select e from Evaluation e where e.apprenant.id = ?1 and " + Evaluation.SANS_RESULTAT_PLUS_RECENT)
public class Evaluation {
    static final String SANS_RESULTAT_PLUS_RECENT = """
            not exists (
                select plusRecente.id from Evaluation plusRecente
                where plusRecente.apprenant = e.apprenant
                  and plusRecente.competence = e.competence
                  and (plusRecente.dateEvaluation > e.dateEvaluation
                       or (plusRecente.dateEvaluation = e.dateEvaluation and plusRecente.id > e.id))
            )
            """;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(optional = false)
    @JoinColumn(name = "apprenant_id", nullable = false)
    private Apprenant apprenant;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private Competence competence;

    @Column(name = "niveau_obtenu", nullable = false)
    private int niveauObtenu;

    @Column(name = "date_evaluation", nullable = false)
    private LocalDate dateEvaluation;

    @Column(columnDefinition = "TEXT")
    private String commentaire;

    public Evaluation(Apprenant apprenant, Competence competence, int niveauObtenu,
                      LocalDate dateEvaluation, String commentaire) {
        this.apprenant = apprenant;
        this.competence = competence;
        this.niveauObtenu = niveauObtenu;
        this.dateEvaluation = dateEvaluation;
        this.commentaire = commentaire;
    }

}
