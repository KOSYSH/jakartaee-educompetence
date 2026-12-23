package ma.ens.educompetence.controller;

import lombok.RequiredArgsConstructor;
import ma.ens.educompetence.service.ApprenantService;
import ma.ens.educompetence.service.EvaluationService;
import ma.ens.educompetence.service.RapportPdfService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
class RapportController {
    private final ApprenantService apprenants;
    private final EvaluationService evaluations;
    private final RapportPdfService rapports;

    @GetMapping("/apprenants/{id}/rapport.pdf")
    ResponseEntity<byte[]> individuel(@PathVariable long id) {
        var apprenant = apprenants.trouver(id);
        if (apprenant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Apprenant introuvable.");
        }
        return telecharger("bilan-apprenant-" + id + ".pdf",
                rapports.individuel(evaluations.progression(apprenant, null)));
    }

    @GetMapping("/rapports/tableau-de-bord.pdf")
    ResponseEntity<byte[]> tableauDeBord() {
        return telecharger("tableau-de-bord.pdf", rapports.global(evaluations.tableauDeBord()));
    }

    private ResponseEntity<byte[]> telecharger(String nom, byte[] contenu) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nom).build().toString())
                .body(contenu);
    }
}
