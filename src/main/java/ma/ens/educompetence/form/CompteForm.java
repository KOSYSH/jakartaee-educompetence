package ma.ens.educompetence.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import ma.ens.educompetence.entity.RoleCompte;

@Getter
@Setter
public class CompteForm {
    @Size(max = 60)
    private String username;
    @Size(max = 72)
    private String password;
    @NotNull(message = "Choisissez un rôle.")
    private RoleCompte role = RoleCompte.ENSEIGNANT;
    private boolean active = true;
}
