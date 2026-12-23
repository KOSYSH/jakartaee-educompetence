package ma.ens.educompetence.form;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CorrectionEvaluationForm {
    @NotNull(message = "Choisissez un niveau obtenu.")
    @Min(value = 1, message = "Le niveau doit être compris entre 1 et 4.")
    @Max(value = 4, message = "Le niveau doit être compris entre 1 et 4.")
    private Integer niveau;

    @NotNull(message = "Saisissez la date de l’évaluation.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @Size(max = 4000)
    private String commentaire;
}
