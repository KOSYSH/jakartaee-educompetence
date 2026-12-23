package ma.ens.educompetence.service;

import ma.ens.educompetence.entity.Apprenant;
import ma.ens.educompetence.entity.Competence;
import ma.ens.educompetence.entity.Evaluation;
import ma.ens.educompetence.repository.ApprenantRepository;
import ma.ens.educompetence.repository.CompetenceRepository;
import ma.ens.educompetence.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvaluationService {
    private final ApprenantRepository apprenants;
    private final CompetenceRepository competences;
    private final EvaluationRepository evaluations;

    @Transactional
    public void enregistrer(Apprenant apprenant, Competence competence, int niveau, LocalDate date, String commentaire) {
        evaluations.save(new Evaluation(apprenant, competence, niveau, date, commentaire));
    }

    public record Correction(long id, long apprenantId, String nom, String competence, int niveau,
                             LocalDate date, String commentaire) {}

    public Correction consulterPourCorrection(long id) {
        Evaluation evaluation = trouverEvaluation(id);
        Apprenant apprenant = evaluation.getApprenant();
        Competence competence = evaluation.getCompetence();
        return new Correction(evaluation.getId(), apprenant.getId(), apprenant.getNomComplet(),
                competence.getCode() + " · " + competence.getLibelle(),
                evaluation.getNiveauObtenu(), evaluation.getDateEvaluation(), evaluation.getCommentaire());
    }

    @Transactional
    public long corriger(long id, int niveau, LocalDate date, String commentaire) {
        Evaluation evaluation = trouverEvaluation(id);
        evaluation.setNiveauObtenu(niveau);
        evaluation.setDateEvaluation(date);
        evaluation.setCommentaire(commentaire);
        return evaluation.getApprenant().getId();
    }

    private Evaluation trouverEvaluation(long id) {
        return evaluations.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Évaluation introuvable."));
    }

    public Progression progression(Apprenant apprenant, Long competenceId) {
        long apprenantId = apprenant.getId();
        List<Competence> catalogue = competences.findAllByOrderByCodeAsc();
        List<Evaluation> actuelles = evaluations.findResultatsActuelsParApprenant(apprenantId);

        Map<Long, Evaluation> parCompetence = new HashMap<>();
        for (Evaluation evaluation : actuelles) {
            parCompetence.put(evaluation.getCompetence().getId(), evaluation);
        }
        List<BilanCompetence> bilan = new ArrayList<>();
        for (Competence competence : catalogue) {
            Evaluation evaluation = parCompetence.get(competence.getId());
            Integer niveau = evaluation == null ? null : evaluation.getNiveauObtenu();
            boolean sousObjectif = niveau != null && niveau < competence.getNiveauAttendu();
            bilan.add(new BilanCompetence(competence, niveau, sousObjectif));
        }

        List<Evaluation> observations;
        if (competenceId == null) {
            observations = evaluations.findByApprenantIdOrderByDateEvaluationDescIdDesc(apprenantId);
        } else {
            observations = evaluations.findByApprenantIdAndCompetenceIdOrderByDateEvaluationDescIdDesc(
                    apprenantId, competenceId);
        }
        List<Historique> historique = new ArrayList<>();
        for (Evaluation evaluation : observations) {
            Competence competence = evaluation.getCompetence();
            historique.add(new Historique(evaluation.getId(), competence.getCode(), competence.getLibelle(),
                    evaluation.getDateEvaluation(), evaluation.getNiveauObtenu(), evaluation.getCommentaire()));
        }
        return new Progression(apprenant, catalogue, bilan, moyenne(actuelles), historique);
    }

    public TableauDeBord tableauDeBord() {
        List<Apprenant> listeApprenants = apprenants.findAllByOrderByNomAscPrenomAscIdAsc();
        List<Evaluation> actuelles = evaluations.findResultatsActuels();

        Map<Long, List<Evaluation>> parApprenant = new HashMap<>();
        for (Evaluation evaluation : actuelles) {
            long id = evaluation.getApprenant().getId();
            List<Evaluation> observations = parApprenant.get(id);
            if (observations == null) {
                observations = new ArrayList<>();
                parApprenant.put(id, observations);
            }
            observations.add(evaluation);
        }

        List<BilanApprenant> bilans = new ArrayList<>();
        for (Apprenant apprenant : listeApprenants) {
            List<Evaluation> observations = parApprenant.getOrDefault(apprenant.getId(), List.of());
            bilans.add(new BilanApprenant(apprenant, moyenne(observations), sousObjectif(observations),
                    observations.size()));
        }
        long totalCompetences = competences.count();
        Indicateurs indicateurs = Indicateurs.calculer(actuelles, listeApprenants.size(), totalCompetences,
                evaluations.historiqueIndicateurs(), LocalDate.now());
        return new TableauDeBord(listeApprenants.size(), totalCompetences, evaluations.count(),
                indicateurs.sousObjectif(), bilans, indicateurs);
    }

    static BigDecimal moyenne(List<Evaluation> evaluationsActuelles) {
        if (evaluationsActuelles.isEmpty()) {
            return null;
        }
        long total = 0;
        for (Evaluation evaluation : evaluationsActuelles) {
            total += evaluation.getNiveauObtenu();
        }
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(evaluationsActuelles.size()), 2, RoundingMode.HALF_UP);
    }

    private long sousObjectif(List<Evaluation> evaluationsActuelles) {
        long ecarts = 0;
        for (Evaluation evaluation : evaluationsActuelles) {
            if (evaluation.getNiveauObtenu() < evaluation.getCompetence().getNiveauAttendu()) {
                ecarts++;
            }
        }
        return ecarts;
    }

    @Value
    public static class BilanCompetence {
        Competence competence;
        Integer niveauObtenu;
        boolean sousObjectif;
    }

    @Value
    public static class Historique {
        Long id;
        String code;
        String libelle;
        LocalDate date;
        int niveau;
        String commentaire;
    }

    @Value
    public static class Progression {
        Apprenant apprenant;
        List<Competence> catalogue;
        List<BilanCompetence> bilan;
        BigDecimal moyenne;
        List<Historique> historique;
    }

    @Value
    public static class BilanApprenant {
        Apprenant apprenant;
        BigDecimal moyenne;
        long sousObjectif;
        int competencesEvaluees;
    }

    @Value
    public static class TableauDeBord {
        long apprenants;
        long competences;
        long evaluations;
        long ecarts;
        List<BilanApprenant> bilans;
        Indicateurs indicateurs;
    }
}
