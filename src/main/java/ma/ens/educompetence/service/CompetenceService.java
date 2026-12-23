package ma.ens.educompetence.service;

import ma.ens.educompetence.entity.Competence;
import ma.ens.educompetence.form.CompetenceForm;
import ma.ens.educompetence.repository.CompetenceRepository;
import ma.ens.educompetence.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompetenceService {
    private final CompetenceRepository competences;
    private final EvaluationRepository evaluations;

    public List<Competence> rechercher(String recherche) {
        String terme = recherche.strip();
        if (terme.isEmpty()) {
            return competences.findAllByOrderByCodeAsc();
        }
        return competences.findByCodeContainingIgnoreCaseOrLibelleContainingIgnoreCaseOrderByCodeAsc(terme, terme);
    }

    public Competence trouver(long id) {
        return competences.findById(id).orElse(null);
    }

    @Transactional
    public void creer(CompetenceForm form) {
        competences.save(new Competence(form.getCode().strip(), form.getLibelle().strip(),
                form.getDescription(), form.getNiveauAttendu()));
    }

    @Transactional
    public boolean modifier(long id, CompetenceForm form) {
        Competence competence = trouver(id);
        if (competence == null) {
            return false;
        }
        competence.modifier(form.getCode().strip(), form.getLibelle().strip(),
                form.getDescription(), form.getNiveauAttendu());
        return true;
    }

    @Transactional
    public ResultatSuppression supprimer(long id) {
        Competence competence = trouver(id);
        if (competence == null) {
            return ResultatSuppression.INTROUVABLE;
        }
        if (evaluations.existsByCompetenceId(id)) {
            return ResultatSuppression.REFUSEE;
        }
        competences.delete(competence);
        return ResultatSuppression.SUPPRIMEE;
    }
}
