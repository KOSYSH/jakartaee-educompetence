package ma.ens.educompetence.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApprenantForm {
    @NotBlank(message = "Saisissez un nom.")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "Saisissez un prénom.")
    @Size(max = 100)
    private String prenom;

    @NotBlank(message = "Saisissez une adresse électronique.")
    @Email(message = "Saisissez une adresse électronique valide.")
    @Size(max = 254)
    private String email;

    @NotBlank(message = "Saisissez une filière.")
    @Size(max = 120)
    private String filiere;
}
