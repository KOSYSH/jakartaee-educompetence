package ma.ens.educompetence.service;

import ma.ens.educompetence.entity.Apprenant;
import ma.ens.educompetence.form.ApprenantForm;
import ma.ens.educompetence.repository.ApprenantRepository;
import ma.ens.educompetence.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApprenantService {
    private final ApprenantRepository apprenants;
    private final EvaluationRepository evaluations;

    public List<Apprenant> rechercher(String recherche) {
        String terme = recherche.strip();
        if (terme.isEmpty()) {
            return apprenants.findAllByOrderByNomAscPrenomAscIdAsc();
        }
        return apprenants.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAscPrenomAscIdAsc(
                terme, terme);
    }

    public Apprenant trouver(long id) {
        return apprenants.findById(id).orElse(null);
    }

    @Transactional
    public void creer(ApprenantForm form) {
        apprenants.save(new Apprenant(form.getNom().strip(), form.getPrenom().strip(),
                form.getEmail().strip(), form.getFiliere().strip()));
    }

    @Transactional
    public boolean modifier(long id, ApprenantForm form) {
        Apprenant apprenant = trouver(id);
        if (apprenant == null) {
            return false;
        }
        apprenant.modifier(form.getNom().strip(), form.getPrenom().strip(),
                form.getEmail().strip(), form.getFiliere().strip());
        return true;
    }

    @Transactional
    public ResultatSuppression supprimer(long id) {
        Apprenant apprenant = trouver(id);
        if (apprenant == null) {
            return ResultatSuppression.INTROUVABLE;
        }
        if (evaluations.existsByApprenantId(id)) {
            return ResultatSuppression.REFUSEE;
        }
        apprenants.delete(apprenant);
        return ResultatSuppression.SUPPRIMEE;
    }
}
