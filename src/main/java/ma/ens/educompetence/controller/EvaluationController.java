package ma.ens.educompetence.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import ma.ens.educompetence.entity.Apprenant;
import ma.ens.educompetence.entity.Competence;
import ma.ens.educompetence.form.EvaluationForm;
import ma.ens.educompetence.form.CorrectionEvaluationForm;
import ma.ens.educompetence.service.ApprenantService;
import ma.ens.educompetence.service.CompetenceService;
import ma.ens.educompetence.service.EvaluationService;
import org.hibernate.exception.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Controller
@RequiredArgsConstructor
class EvaluationController {
    private final EvaluationService evaluations;
    private final ApprenantService apprenants;
    private final CompetenceService competences;

    @GetMapping("/")
    String tableauDeBord(Model model) {
        model.addAttribute("tableau", evaluations.tableauDeBord());
        return "tableau-de-bord";
    }

    @GetMapping("/evaluations/nouvelle")
    String nouvelle(HttpServletRequest request, HttpServletResponse response, Model model) throws IOException {
        Long apprenantId;
        try {
            apprenantId = identifiantOptionnel(request.getParameter("apprenantId"));
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
        if (apprenantId != null && apprenants.trouver(apprenantId) == null) {
            return introuvable("Cet apprenant est introuvable.", model, response);
        }
        model.addAttribute("evaluationForm", new EvaluationForm(apprenantId, null, null, LocalDate.now().toString(), ""));
        return formulaire(model);
    }

    @PostMapping("/evaluations")
    String enregistrer(@Valid @ModelAttribute EvaluationForm evaluationForm, BindingResult resultat,
                       Model model, RedirectAttributes redirect) {
        Integer niveau = evaluationForm.getNiveauObtenu();
        LocalDate date = null;
        if (!resultat.hasFieldErrors("dateEvaluation")) {
            try {
                date = LocalDate.parse(evaluationForm.getDateEvaluation());
            } catch (DateTimeParseException ex) {
                resultat.rejectValue("dateEvaluation", "evaluation.date.invalide", "Saisissez une date valide.");
            }
        }
        if (resultat.hasErrors()) {
            return formulaire(model);
        }
        Apprenant apprenant = apprenants.trouver(evaluationForm.getApprenantId());
        if (apprenant == null) {
            resultat.rejectValue("apprenantId", "evaluation.apprenant.introuvable", "Cet apprenant est introuvable.");
            return formulaire(model);
        }
        Competence competence = competences.trouver(evaluationForm.getCompetenceId());
        if (competence == null) {
            resultat.rejectValue("competenceId", "evaluation.competence.introuvable", "Cette compétence est introuvable.");
            return formulaire(model);
        }
        try {
            evaluations.enregistrer(apprenant, competence, niveau, date, evaluationForm.getCommentaire());
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException
                    && ((ConstraintViolationException) ex.getCause()).getSQLException().getErrorCode() == 1452) {
                resultat.reject("evaluation.invalide", "L’apprenant ou la compétence n’est plus disponible.");
                return formulaire(model);
            }
            throw ex;
        }
        redirect.addFlashAttribute("succes", "L’évaluation a été enregistrée.");
        return "redirect:/apprenants/" + apprenant.getId() + "/progression";
    }

    @GetMapping("/evaluations/{id}/modifier")
    String preparerCorrection(@PathVariable long id, Model model) {
        var evaluation = evaluations.consulterPourCorrection(id);
        model.addAttribute("evaluation", evaluation);
        model.addAttribute("correctionEvaluationForm", new CorrectionEvaluationForm(
                evaluation.niveau(), evaluation.date(), evaluation.commentaire()));
        return "evaluation-correction";
    }

    @PostMapping("/evaluations/{id}/modifier")
    String corriger(@PathVariable long id, @Valid @ModelAttribute CorrectionEvaluationForm correctionEvaluationForm,
                    BindingResult erreurs, Model model, RedirectAttributes redirect) {
        if (erreurs.hasErrors()) {
            model.addAttribute("evaluation", evaluations.consulterPourCorrection(id));
            return "evaluation-correction";
        }
        long apprenantId = evaluations.corriger(id, correctionEvaluationForm.getNiveau(),
                correctionEvaluationForm.getDate(), correctionEvaluationForm.getCommentaire());
        redirect.addFlashAttribute("succes", "L’évaluation a été modifiée.");
        return "redirect:/apprenants/" + apprenantId + "/progression";
    }

    @GetMapping("/apprenants/{id}/progression")
    String progression(@PathVariable long id, HttpServletRequest request, HttpServletResponse response,
                       Model model) throws IOException {
        Long competenceId;
        try {
            competenceId = identifiantOptionnel(request.getParameter("competenceId"));
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
        Apprenant apprenant = apprenants.trouver(id);
        if (apprenant == null) {
            return introuvable("Cet apprenant est introuvable.", model, response);
        }
        if (competenceId != null && competences.trouver(competenceId) == null) {
            return introuvable("Cette compétence est introuvable.", model, response);
        }
        var progression = evaluations.progression(apprenant, competenceId);
        model.addAttribute("progression", progression);
        if (competenceId != null) {
            model.addAttribute("chronologie", progression.getHistorique().reversed());
        }
        model.addAttribute("competenceId", competenceId);
        return "progression";
    }

    private Long identifiantOptionnel(String valeur) {
        return valeur == null || valeur.isBlank() ? null : Long.valueOf(valeur.strip());
    }

    private String introuvable(String message, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("message", message);
        return "error/404";
    }

    private String formulaire(Model model) {
        model.addAttribute("apprenants", apprenants.rechercher(""));
        model.addAttribute("competences", competences.rechercher(""));
        return "evaluation-form";
    }
}
