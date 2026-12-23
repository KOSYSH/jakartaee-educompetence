package ma.ens.educompetence.repository;

import ma.ens.educompetence.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    interface Observation {
        long getApprenantId();
        long getCompetenceId();
        int getNiveau();
        int getAttendu();
        LocalDate getDate();
    }

    @Query("""
            select e.apprenant.id as apprenantId, e.competence.id as competenceId, e.niveauObtenu as niveau,
                   e.competence.niveauAttendu as attendu, e.dateEvaluation as date
            from Evaluation e order by e.dateEvaluation, e.id
            """)
    List<Observation> historiqueIndicateurs();

    boolean existsByApprenantId(long apprenantId);

    boolean existsByCompetenceId(long competenceId);

    List<Evaluation> findResultatsActuels();

    List<Evaluation> findResultatsActuelsParApprenant(long apprenantId);

    List<Evaluation> findByApprenantIdOrderByDateEvaluationDescIdDesc(long apprenantId);

    List<Evaluation> findByApprenantIdAndCompetenceIdOrderByDateEvaluationDescIdDesc(
            long apprenantId, long competenceId);
}
