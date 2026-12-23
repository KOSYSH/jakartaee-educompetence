# Cahier de conception · EduCompetence

EduCompetence aide un enseignant à suivre la maîtrise des compétences dans une approche par compétences. Il tient à jour les apprenants et le référentiel, enregistre les résultats datés et utilise la progression pour identifier les besoins de renforcement. Le périmètre vient des pages 4–5 et 20–21 du cahier des charges Web.

## Besoins fonctionnels et critères

| Besoin | Résultat attendu |
| --- | --- |
| Gérer les apprenants | Liste et recherche, fiche, création, modification et suppression des fiches sans évaluation. |
| Gérer le référentiel | Liste et recherche, détail, création, modification et suppression autorisée. Chaque code est unique. |
| Évaluer un apprenant | Choisir un apprenant et une compétence, saisir une date, un niveau entier de 1 à 4 et un commentaire facultatif. Plusieurs évaluations d’un même couple sont possibles. |
| Consulter la progression | Voir l’historique par compétence, le dernier niveau, le niveau attendu, la moyenne et les écarts. |
| Consulter les résultats | Voir les compteurs et les résultats de chaque apprenant sur le tableau de bord. |

## Diagramme de cas d’utilisation UML

```mermaid
flowchart LR
    E(["👤 Enseignant"])
    subgraph S["EduCompetence"]
        A(["Gérer les apprenants"])
        C(["Gérer le référentiel de compétences"])
        V(["Enregistrer une évaluation"])
        P(["Consulter la progression individuelle"])
        H(["Consulter l’historique par compétence"])
        D(["Consulter le tableau de bord"])
    end
    E --- A
    E --- C
    E --- V
    E --- P
    E --- H
    E --- D
```

## Diagramme de classes UML

```mermaid
classDiagram
    class Apprenant {
        Long id
        String nom
        String prenom
        String email
        String filiere
    }
    class Competence {
        Long id
        String code
        String libelle
        String description
        int niveauAttendu
    }
    class Evaluation {
        Long id
        int niveauObtenu
        LocalDate dateEvaluation
        String commentaire
    }
    Evaluation "0..*" --> "1" Apprenant : apprenant
    Evaluation "0..*" --> "1" Competence : competence
```

## Règles de gestion

- L’évaluation exige deux références valides. Les niveaux attendu et obtenu sont compris entre 1 et 4.
- Le bilan de chaque couple apprenant et compétence prend la date la plus récente. Pour deux évaluations le même jour, l’identifiant le plus grand départage les résultats.
- La moyenne courante utilise les derniers niveaux des compétences évaluées. Une compétence sans résultat est affichée comme « Non évalué ». Un résultat inférieur à l’objectif est affiché comme « À renforcer ».
- L’historique est conservé lors de la consultation du bilan. La suppression d’un apprenant ou d’une compétence référencée est refusée. Une fiche sans évaluation peut être supprimée.
- Le formulaire ajoute des évaluations successives. Les évaluations permettent l’enregistrement et la consultation prévus par le sujet.

## Architecture et critères techniques

Spring MVC reçoit les formulaires. Les contrôleurs appellent des services qui portent les règles métier et utilisent les dépôts Spring Data JPA. Le contrôleur alimente le modèle de vue. Thymeleaf génère le HTML et Bootstrap fournit les styles et les grilles. MariaDB conserve les données. Les cinq écrans sont utilisables avec des largeurs de navigateur différentes.
