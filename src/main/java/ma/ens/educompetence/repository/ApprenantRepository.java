package ma.ens.educompetence.repository;

import ma.ens.educompetence.entity.Apprenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprenantRepository extends JpaRepository<Apprenant, Long> {
    List<Apprenant> findAllByOrderByNomAscPrenomAscIdAsc();

    List<Apprenant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAscPrenomAscIdAsc(
            String nom, String prenom);
}
