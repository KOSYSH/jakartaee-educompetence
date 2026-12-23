package ma.ens.educompetence.service;

import ma.ens.educompetence.entity.Apprenant;
import ma.ens.educompetence.entity.Competence;
import ma.ens.educompetence.entity.Evaluation;
import ma.ens.educompetence.repository.ApprenantRepository;
import ma.ens.educompetence.repository.CompetenceRepository;
import ma.ens.educompetence.repository.EvaluationRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EvaluationServiceTest {
    @Test
    void calculeLeBilanSansConfondreSousObjectifEtNonEvalue() {
        var apprenants = mock(ApprenantRepository.class);
        var competences = mock(CompetenceRepository.class);
        var evaluations = mock(EvaluationRepository.class);
        var service = new EvaluationService(apprenants, competences, evaluations);

        var salma = apprenantAvecId(1L);
        var ilyas = apprenantAvecId(2L);
        var modelisation = new Competence("A", "Modélisation", "", 3);
        var validation = new Competence("B", "Validation", "", 4);
        var date = LocalDate.of(2026, 10, 19);
        when(apprenants.findAllByOrderByNomAscPrenomAscIdAsc()).thenReturn(List.of(salma, ilyas));
        when(evaluations.findResultatsActuels()).thenReturn(List.of(
                new Evaluation(salma, modelisation, 3, date, ""),
                new Evaluation(salma, validation, 2, date, "")));
        when(evaluations.count()).thenReturn(3L);

        var tableau = service.tableauDeBord();

        assertThat(tableau.getEvaluations()).isEqualTo(3);
        assertThat(tableau.getEcarts()).isEqualTo(1);
        assertThat(tableau.getBilans().getFirst().getMoyenne()).isEqualByComparingTo("2.50");
        assertThat(tableau.getBilans().getFirst().getCompetencesEvaluees()).isEqualTo(2);
        assertThat(tableau.getBilans().getLast().getMoyenne()).isNull();
        assertThat(tableau.getBilans().getLast().getCompetencesEvaluees()).isZero();
    }

    private Apprenant apprenantAvecId(long id) {
        Apprenant apprenant = mock(Apprenant.class);
        when(apprenant.getId()).thenReturn(id);
        return apprenant;
    }
}
