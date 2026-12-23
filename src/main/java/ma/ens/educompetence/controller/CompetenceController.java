package ma.ens.educompetence.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import ma.ens.educompetence.entity.Competence;
import ma.ens.educompetence.form.CompetenceForm;
import ma.ens.educompetence.service.CompetenceService;
import ma.ens.educompetence.service.ResultatSuppression;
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

@Controller
@RequiredArgsConstructor
class CompetenceController {
    private final CompetenceService competences;

    @GetMapping("/competences")
    String liste(HttpServletRequest request, Model model) {
        String q = request.getParameter("q");
        if (q == null) {
            q = "";
        }
        model.addAttribute("competences", competences.rechercher(q));
        model.addAttribute("q", q);
        return "competences";
    }

    @GetMapping("/competences/nouvelle")
    String nouvelle(Model model) {
        model.addAttribute("competenceForm", new CompetenceForm());
        return formulaire(null, model);
    }

    @GetMapping("/competences/{id}")
    String detail(@PathVariable long id, Model model, HttpServletResponse response) {
        Competence competence = competences.trouver(id);
        if (competence == null) {
            return introuvable(model, response);
        }
        model.addAttribute("competence", competence);
        return "competence-detail";
    }

    @GetMapping("/competences/{id}/modifier")
    String edition(@PathVariable long id, Model model, HttpServletResponse response) {
        Competence competence = competences.trouver(id);
        if (competence == null) {
            return introuvable(model, response);
        }
        model.addAttribute("competenceForm", new CompetenceForm(competence.getCode(), competence.getLibelle(),
                competence.getDescription(), competence.getNiveauAttendu()));
        return formulaire(id, model);
    }

    @PostMapping("/competences")
    String creer(@Valid @ModelAttribute CompetenceForm competenceForm, BindingResult resultat,
                 Model model, RedirectAttributes redirect) {
        if (resultat.hasErrors()) {
            return formulaire(null, model);
        }
        try {
            competences.creer(competenceForm);
        } catch (DataIntegrityViolationException ex) {
            signalerCodeDuplique(ex, resultat);
            return formulaire(null, model);
        }
        redirect.addFlashAttribute("succes", "La compétence a été ajoutée.");
        return "redirect:/competences";
    }

    @PostMapping("/competences/{id}/modifier")
    String modifier(@PathVariable long id, @Valid @ModelAttribute CompetenceForm competenceForm,
                    BindingResult resultat, Model model, HttpServletResponse response, RedirectAttributes redirect) {
        if (resultat.hasErrors()) {
            if (competences.trouver(id) == null) {
                return introuvable(model, response);
            }
            return formulaire(id, model);
        }
        try {
            if (!competences.modifier(id, competenceForm)) {
                return introuvable(model, response);
            }
        } catch (DataIntegrityViolationException ex) {
            signalerCodeDuplique(ex, resultat);
            return formulaire(id, model);
        }
        redirect.addFlashAttribute("succes", "La compétence a été modifiée.");
        return "redirect:/competences/" + id;
    }

    @PostMapping("/competences/{id}/supprimer")
    String supprimer(@PathVariable long id, Model model, HttpServletResponse response, RedirectAttributes redirect) {
        ResultatSuppression resultat;
        try {
            resultat = competences.supprimer(id);
        } catch (DataIntegrityViolationException ex) {
            resultat = ResultatSuppression.REFUSEE;
        }
        if (resultat == ResultatSuppression.INTROUVABLE) {
            return introuvable(model, response);
        }
        if (resultat == ResultatSuppression.REFUSEE) {
            redirect.addFlashAttribute("erreur", "Cette compétence a déjà été évaluée. Son historique est conservé.");
            return "redirect:/competences/" + id;
        }
        redirect.addFlashAttribute("succes", "La compétence a été supprimée.");
        return "redirect:/competences";
    }

    private void signalerCodeDuplique(DataIntegrityViolationException ex, BindingResult resultat) {
        if (ex.getCause() instanceof ConstraintViolationException
                && ((ConstraintViolationException) ex.getCause()).getSQLException().getErrorCode() == 1062) {
            resultat.rejectValue("code", "competence.code.utilise", "Ce code de compétence est déjà utilisé.");
        } else {
            throw ex;
        }
    }

    private String introuvable(Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("message", "Cette compétence est introuvable.");
        return "error/404";
    }

    private String formulaire(Long id, Model model) {
        model.addAttribute("identifiant", id);
        return "competence-form";
    }
}
