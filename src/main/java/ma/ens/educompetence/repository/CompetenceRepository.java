package ma.ens.educompetence.repository;

import ma.ens.educompetence.entity.Competence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetenceRepository extends JpaRepository<Competence, Long> {
    List<Competence> findAllByOrderByCodeAsc();

    List<Competence> findByCodeContainingIgnoreCaseOrLibelleContainingIgnoreCaseOrderByCodeAsc(
            String code, String libelle);
}
