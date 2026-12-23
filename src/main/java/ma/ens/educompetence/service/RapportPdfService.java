package ma.ens.educompetence.service;

import org.openpdf.text.*;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

@Service
public class RapportPdfService {
    private static final Color ENCRE = new Color(20, 46, 74);
    private static final Color ENTETE = new Color(234, 240, 246);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] individuel(EvaluationService.Progression progression) {
        return document("Bilan individuel", pdf -> {
            var apprenant = progression.getApprenant();
            paragraphe(pdf, apprenant.getNomComplet() + " · " + apprenant.getFiliere());
            paragraphe(pdf, "Maîtrise moyenne : " + nombre(progression.getMoyenne(), " / 4"));
            PdfPTable bilan = tableau("Compétence", "Attendu / 4", "Obtenu / 4", "Bilan");
            for (var ligne : progression.getBilan()) {
                Integer niveau = ligne.getNiveauObtenu();
                String etat = niveau == null ? "Non évalué" : ligne.isSousObjectif() ? "À renforcer" : "Objectif atteint";
                ajouterLigne(bilan, ligne.getCompetence().getCode() + " · " + ligne.getCompetence().getLibelle(),
                        String.valueOf(ligne.getCompetence().getNiveauAttendu()),
                        niveau == null ? "—" : niveau.toString(), etat);
            }
            pdf.add(bilan);
            paragraphe(pdf, "Historique des évaluations");
            if (progression.getHistorique().isEmpty()) {
                paragraphe(pdf, "Aucune évaluation enregistrée.");
                return;
            }
            PdfPTable historique = tableau("Date", "Compétence", "Niveau / 4", "Commentaire");
            historique.setWidths(new float[]{1, 2, .75f, 3});
            for (var observation : progression.getHistorique()) {
                ajouterLigne(historique, DATE.format(observation.getDate()),
                        observation.getCode() + " · " + observation.getLibelle(),
                        String.valueOf(observation.getNiveau()), observation.getCommentaire());
            }
            pdf.add(historique);
        });
    }

    public byte[] global(EvaluationService.TableauDeBord tableau) {
        return document("Tableau de bord", pdf -> {
            var kpi = tableau.getIndicateurs();
            paragraphe(pdf, tableau.getApprenants() + " apprenants · " + tableau.getCompetences() + " compétences · "
                    + tableau.getEvaluations() + " évaluations enregistrées");
            paragraphe(pdf, "Maîtrise moyenne : " + nombre(kpi.moyenne(), " / 4")
                    + " · Taux d’atteinte : " + nombre(kpi.tauxAtteinte(), " %")
                    + " · Couverture : " + nombre(kpi.couverture(), " %"));
            paragraphe(pdf, "Chaque résultat actuel correspond à la dernière évaluation d’un couple apprenant–compétence. "
                    + "Le taux d’atteinte porte sur les couples évalués. La couverture porte sur tous les couples possibles.");
            PdfPTable bilans = tableau("Apprenant", "Filière", "Moyenne / 4", "À renforcer");
            for (var ligne : tableau.getBilans()) {
                ajouterLigne(bilans, ligne.getApprenant().getNomComplet(), ligne.getApprenant().getFiliere(),
                        nombre(ligne.getMoyenne(), ""), String.valueOf(ligne.getSousObjectif()));
            }
            pdf.add(bilans);
            if (!kpi.evolution().isEmpty()) {
                paragraphe(pdf, "Évolution mensuelle du taux d’atteinte");
                PdfPTable evolution = tableau("Mois", "Atteints / évalués", "Taux");
                for (var mois : kpi.evolution()) {
                    ajouterLigne(evolution, mois.mois().toString(), mois.atteints() + " / " + mois.evalues(),
                            nombre(mois.tauxAtteinte(), " %"));
                }
                pdf.add(evolution);
            }
        });
    }

    private static byte[] document(String titre, Consumer<Document> contenu) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Document pdf = new Document(PageSize.A4);
        PdfWriter.getInstance(pdf, sortie);
        pdf.addTitle(titre + " · EduCompetence");
        pdf.open();
        try {
            pdf.add(new Paragraph(titre, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Font.BOLD, ENCRE)));
            paragraphe(pdf, "EduCompetence · " + DATE.format(LocalDate.now()));
            contenu.accept(pdf);
        } finally {
            pdf.close();
        }
        return sortie.toByteArray();
    }

    private static void paragraphe(Document pdf, String texte) {
        Paragraph p = new Paragraph(texte);
        p.setSpacingAfter(8);
        pdf.add(p);
    }

    private static PdfPTable tableau(String... titres) {
        PdfPTable table = new PdfPTable(titres.length);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSpacingAfter(14);
        table.setSplitLate(false);
        for (String titre : titres) {
            PdfPCell cellule = cellule(titre);
            cellule.setBackgroundColor(ENTETE);
            table.addCell(cellule);
        }
        return table;
    }

    private static void ajouterLigne(PdfPTable table, String... valeurs) {
        for (String valeur : valeurs) {
            table.addCell(cellule(valeur));
        }
    }

    private static PdfPCell cellule(String valeur) {
        PdfPCell cellule = new PdfPCell(new Phrase(valeur == null ? "" : valeur));
        cellule.setPadding(6);
        return cellule;
    }

    private static String nombre(BigDecimal valeur, String unite) {
        return valeur == null ? "Non évalué" : valeur.toPlainString().replace('.', ',') + unite;
    }
}
