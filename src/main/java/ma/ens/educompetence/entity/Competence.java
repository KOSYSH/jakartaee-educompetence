package ma.ens.educompetence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competence")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Competence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "niveau_attendu", nullable = false)
    private int niveauAttendu;

    public Competence(String code, String libelle, String description, int niveauAttendu) {
        modifier(code, libelle, description, niveauAttendu);
    }

    public void modifier(String code, String libelle, String description, int niveauAttendu) {
        this.code = code;
        this.libelle = libelle;
        this.description = description;
        this.niveauAttendu = niveauAttendu;
    }

}
