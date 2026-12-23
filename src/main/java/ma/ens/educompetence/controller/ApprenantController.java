package ma.ens.educompetence.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import ma.ens.educompetence.entity.Apprenant;
import ma.ens.educompetence.form.ApprenantForm;
import ma.ens.educompetence.service.ApprenantService;
import ma.ens.educompetence.service.ResultatSuppression;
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
class ApprenantController {
    private final ApprenantService apprenants;

    @GetMapping("/apprenants")
    String liste(HttpServletRequest request, Model model) {
        String q = request.getParameter("q");
        if (q == null) {
            q = "";
        }
        model.addAttribute("apprenants", apprenants.rechercher(q));
        model.addAttribute("q", q);
        return "apprenants";
    }

    @GetMapping("/apprenants/nouveau")
    String nouveau(Model model) {
        model.addAttribute("apprenantForm", new ApprenantForm());
        return formulaire(null, model);
    }

    @GetMapping("/apprenants/{id}")
    String detail(@PathVariable long id, Model model, HttpServletResponse response) {
        Apprenant apprenant = apprenants.trouver(id);
        if (apprenant == null) {
            return introuvable(model, response);
        }
        model.addAttribute("apprenant", apprenant);
        return "apprenant-detail";
    }

    @GetMapping("/apprenants/{id}/modifier")
    String edition(@PathVariable long id, Model model, HttpServletResponse response) {
        Apprenant apprenant = apprenants.trouver(id);
        if (apprenant == null) {
            return introuvable(model, response);
        }
        model.addAttribute("apprenantForm", new ApprenantForm(apprenant.getNom(), apprenant.getPrenom(),
                apprenant.getEmail(), apprenant.getFiliere()));
        return formulaire(id, model);
    }

    @PostMapping("/apprenants")
    String creer(@Valid @ModelAttribute ApprenantForm apprenantForm, BindingResult resultat,
                 Model model, RedirectAttributes redirect) {
        if (resultat.hasErrors()) {
            return formulaire(null, model);
        }
        apprenants.creer(apprenantForm);
        redirect.addFlashAttribute("succes", "L’apprenant a été ajouté.");
        return "redirect:/apprenants";
    }

    @PostMapping("/apprenants/{id}/modifier")
    String modifier(@PathVariable long id, @Valid @ModelAttribute ApprenantForm apprenantForm,
                    BindingResult resultat, Model model, HttpServletResponse response,
                    RedirectAttributes redirect) {
        if (resultat.hasErrors()) {
            if (apprenants.trouver(id) == null) {
                return introuvable(model, response);
            }
            return formulaire(id, model);
        }
        if (!apprenants.modifier(id, apprenantForm)) {
            return introuvable(model, response);
        }
        redirect.addFlashAttribute("succes", "L’apprenant a été modifié.");
        return "redirect:/apprenants/" + id;
    }

    @PostMapping("/apprenants/{id}/supprimer")
    String supprimer(@PathVariable long id, Model model, HttpServletResponse response, RedirectAttributes redirect) {
        ResultatSuppression resultat;
        try {
            resultat = apprenants.supprimer(id);
        } catch (DataIntegrityViolationException ex) {
            resultat = ResultatSuppression.REFUSEE;
        }
        if (resultat == ResultatSuppression.INTROUVABLE) {
            return introuvable(model, response);
        }
        if (resultat == ResultatSuppression.REFUSEE) {
            redirect.addFlashAttribute("erreur", "Cet apprenant a déjà été évalué. Ses évaluations sont conservées.");
            return "redirect:/apprenants/" + id;
        }
        redirect.addFlashAttribute("succes", "L’apprenant a été supprimé.");
        return "redirect:/apprenants";
    }

    private String introuvable(Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("message", "Cet apprenant est introuvable.");
        return "error/404";
    }

    private String formulaire(Long id, Model model) {
        model.addAttribute("identifiant", id);
        return "apprenant-form";
    }
}
