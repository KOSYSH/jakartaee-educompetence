package ma.ens.educompetence.service;

import ma.ens.educompetence.entity.Evaluation;
import ma.ens.educompetence.repository.EvaluationRepository.Observation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public record Indicateurs(BigDecimal moyenne, BigDecimal tauxAtteinte, BigDecimal couverture,
                          long atteints, long sousObjectif, long nonEvalues,
                          List<Palier> distribution, List<Mois> evolution) {
    public record Palier(int niveau, long nombre) {}
    public record Mois(YearMonth mois, long atteints, long evalues, BigDecimal tauxAtteinte) {}
    private record Couple(long apprenant, long competence) {}

    static Indicateurs calculer(List<Evaluation> actuelles, long apprenants, long competences,
                                List<Observation> historique, LocalDate aujourdHui) {
        long[] effectifs = new long[4];
        long atteints = 0;
        for (Evaluation evaluation : actuelles) {
            effectifs[evaluation.getNiveauObtenu() - 1]++;
            if (evaluation.getNiveauObtenu() >= evaluation.getCompetence().getNiveauAttendu()) {
                atteints++;
            }
        }
        List<Palier> distribution = new ArrayList<>(4);
        for (int i = 0; i < effectifs.length; i++) {
            distribution.add(new Palier(i + 1, effectifs[i]));
        }
        long possibles = apprenants * competences;
        long evalues = actuelles.size();
        return new Indicateurs(EvaluationService.moyenne(actuelles), taux(atteints, evalues),
                taux(evalues, possibles), atteints, evalues - atteints, possibles - evalues,
                List.copyOf(distribution), evolution(historique, aujourdHui));
    }

    static List<Mois> evolution(List<Observation> historique, LocalDate aujourdHui) {
        if (historique.isEmpty()) {
            return List.of();
        }

        YearMonth premier = YearMonth.from(historique.getFirst().getDate());
        YearMonth fin = YearMonth.from(aujourdHui);
        if (premier.isAfter(fin)) {
            return List.of();
        }
        YearMonth debut = fin.minusMonths(11);
        if (premier.isAfter(debut)) {
            debut = premier;
        }

        Map<Couple, Boolean> derniers = new HashMap<>();
        List<Mois> points = new ArrayList<>();
        int position = 0;
        long atteints = 0;
        for (YearMonth mois = debut; !mois.isAfter(fin); mois = mois.plusMonths(1)) {
            LocalDate borne = mois.equals(fin) ? aujourdHui : mois.atEndOfMonth();
            while (position < historique.size() && !historique.get(position).getDate().isAfter(borne)) {
                Observation note = historique.get(position++);
                boolean atteint = note.getNiveau() >= note.getAttendu();
                Boolean ancien = derniers.put(new Couple(note.getApprenantId(), note.getCompetenceId()), atteint);
                if (Boolean.TRUE.equals(ancien)) {
                    atteints--;
                }
                if (atteint) {
                    atteints++;
                }
            }
            points.add(new Mois(mois, atteints, derniers.size(), taux(atteints, derniers.size())));
        }
        return List.copyOf(points);
    }

    private static BigDecimal taux(long numerateur, long denominateur) {
        return denominateur == 0 ? null : BigDecimal.valueOf(numerateur).movePointRight(2)
                .divide(BigDecimal.valueOf(denominateur), 2, RoundingMode.HALF_UP);
    }
}
