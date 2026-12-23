package ma.ens.educompetence.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationForm {
    @NotNull(message = "Choisissez un apprenant.")
    private Long apprenantId;

    @NotNull(message = "Choisissez une compétence.")
    private Long competenceId;

    @NotNull(message = "Choisissez un niveau obtenu.")
    @Min(value = 1, message = "Le niveau doit être compris entre 1 et 4.")
    @Max(value = 4, message = "Le niveau doit être compris entre 1 et 4.")
    private Integer niveauObtenu;

    @NotBlank(message = "Saisissez la date de l’évaluation.")
    private String dateEvaluation;

    @Size(max = 4000)
    private String commentaire;
}
