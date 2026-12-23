# Modèle relationnel · EduCompetence

Le [script de création](../database/schema.sql) définit les trois tables suivantes.

| Relation | Colonnes et contraintes |
| --- | --- |
| **APPRENANT** | `id` BIGINT (PK), `nom` VARCHAR(100), `prenom` VARCHAR(100), `email` VARCHAR(254), `filiere` VARCHAR(120). |
| **COMPETENCE** | `id` BIGINT (PK), `code` VARCHAR(30) unique, `libelle` VARCHAR(150), `description` TEXT facultative, `niveau_attendu` INT entre 1 et 4. |
| **EVALUATION** | `id` BIGINT (PK), `apprenant_id` BIGINT (FK vers APPRENANT), `competence_id` BIGINT (FK vers COMPETENCE), `niveau_obtenu` INT entre 1 et 4, `date_evaluation` DATE, `commentaire` TEXT facultatif. |

Les deux clés étrangères sont obligatoires. Le couple `(apprenant_id, competence_id)` peut apparaître plusieurs fois et chaque évaluation possède sa propre clé. Les références bloquent la suppression d’un parent associé à une évaluation. L’index sur `(apprenant_id, competence_id, date_evaluation, id)` facilite la sélection du dernier résultat pour chaque couple.
