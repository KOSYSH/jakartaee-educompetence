package ma.ens.educompetence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "apprenant")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Apprenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 120)
    private String filiere;

    public Apprenant(String nom, String prenom, String email, String filiere) {
        modifier(nom, prenom, email, filiere);
    }

    public void modifier(String nom, String prenom, String email, String filiere) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.filiere = filiere;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
