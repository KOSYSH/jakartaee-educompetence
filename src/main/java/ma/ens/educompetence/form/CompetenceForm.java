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
public class CompetenceForm {
    @NotBlank(message = "Saisissez un code.")
    @Size(max = 30)
    private String code;

    @NotBlank(message = "Saisissez un libellé.")
    @Size(max = 150)
    private String libelle;

    @Size(max = 4000)
    private String description;

    @NotNull(message = "Choisissez un niveau attendu.")
    @Min(value = 1, message = "Le niveau doit être compris entre 1 et 4.")
    @Max(value = 4, message = "Le niveau doit être compris entre 1 et 4.")
    private Integer niveauAttendu;
}
