package ma.ens.educompetence.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ens.educompetence.entity.RoleCompte;
import ma.ens.educompetence.form.CompteForm;
import ma.ens.educompetence.service.AccountService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comptes")
@RequiredArgsConstructor
class CompteController {
    private final AccountService comptes;

    @GetMapping
    String liste(Model model) {
        model.addAttribute("comptes", comptes.lister());
        return "comptes";
    }

    @GetMapping("/nouveau")
    String nouveau(Model model) {
        model.addAttribute("compteForm", new CompteForm());
        return formulaire(null, model);
    }

    @GetMapping("/{id}/modifier")
    String edition(@PathVariable long id, Model model) {
        var compte = comptes.consulter(id);
        var form = new CompteForm();
        form.setRole(compte.role());
        form.setActive(compte.active());
        model.addAttribute("compteForm", form);
        return formulaire(compte, model);
    }

    @PostMapping
    String creer(@Valid @ModelAttribute CompteForm compteForm, BindingResult erreurs,
                 Model model, RedirectAttributes redirect) {
        if (!erreurs.hasErrors()) {
            try {
                comptes.creer(compteForm.getUsername(), compteForm.getPassword(), compteForm.getRole(), compteForm.isActive());
                redirect.addFlashAttribute("succes", "Le compte a été créé.");
                return "redirect:/comptes";
            } catch (IllegalArgumentException ex) {
                erreurs.reject("compte.invalide", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                erreurs.rejectValue("username", "compte.identifiant", "Cet identifiant est déjà utilisé.");
            }
        }
        return formulaire(null, model);
    }

    @PostMapping("/{id}/modifier")
    String modifier(@PathVariable long id, @Valid @ModelAttribute CompteForm compteForm, BindingResult erreurs,
                    Model model, RedirectAttributes redirect) {
        var compte = comptes.consulter(id);
        if (!erreurs.hasErrors()) {
            try {
                comptes.modifier(id, compteForm.getRole(), compteForm.isActive(), compteForm.getPassword());
                redirect.addFlashAttribute("succes", "Le compte a été modifié.");
                return "redirect:/comptes";
            } catch (IllegalArgumentException ex) {
                erreurs.reject("compte.invalide", ex.getMessage());
            }
        }
        return formulaire(compte, model);
    }

    private String formulaire(AccountService.Resume compte, Model model) {
        model.addAttribute("compte", compte);
        model.addAttribute("roles", RoleCompte.values());
        return "compte-form";
    }
}
