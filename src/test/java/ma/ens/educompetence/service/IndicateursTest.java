package ma.ens.educompetence.service;

import ma.ens.educompetence.repository.EvaluationRepository.Observation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class IndicateursTest {
    @Test
    void utiliseLeDernierResultatDeChaqueCoupleAChaqueMois() {
        var historique = List.<Observation>of(
                new Note(1, 1, 1, 3, LocalDate.of(2026, 8, 12)),
                new Note(1, 1, 3, 3, LocalDate.of(2026, 9, 10)),
                new Note(2, 1, 1, 3, LocalDate.of(2026, 9, 17)),
                new Note(2, 1, 4, 3, LocalDate.of(2026, 10, 4)),
                new Note(1, 1, 1, 3, LocalDate.of(2026, 11, 28)));

        var points = Indicateurs.evolution(historique, LocalDate.of(2026, 11, 18));

        assertThat(points).extracting(Indicateurs.Mois::mois).containsExactly(
                YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10), YearMonth.of(2026, 11));
        assertThat(points).extracting(Indicateurs.Mois::atteints).containsExactly(0L, 1L, 2L, 2L);
        assertThat(points).extracting(Indicateurs.Mois::evalues).containsExactly(1L, 2L, 2L, 2L);
        assertThat(points.get(1).tauxAtteinte()).isEqualByComparingTo("50.00");
    }

    private record Note(long getApprenantId, long getCompetenceId, int getNiveau,
                        int getAttendu, LocalDate getDate) implements Observation {}
}
