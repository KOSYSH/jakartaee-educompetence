# EduCompetence — Mini-projet Thymeleaf

L’application permet à un enseignant de gérer les apprenants et les compétences, d’enregistrer les évaluations et de suivre la progression. Le projet utilise Spring Boot, Spring MVC, Spring Data JPA et Thymeleaf.

## Démarrer dans IntelliJ IDEA

Ouvrir le projet Maven avec Java 25. Créer la base `educompetence` et un compte dédié sur MariaDB ou MySQL. Exécuter `database/schema.sql`, puis `database/demo.sql` pour charger les données fictives.

Dans la configuration de `EduCompetenceApplication`, renseigner `EDU_DB_URL`, `EDU_DB_USER` et `EDU_DB_PASSWORD`. Au premier démarrage sur une base vide, renseigner aussi `EDU_ADMIN_USERNAME` et `EDU_ADMIN_PASSWORD` avec un mot de passe d’au moins 12 caractères. Exécuter la classe principale avec **Run** et ouvrir l’application sur le port 8080 ou sur le port indiqué dans la console.

![EduCompetenceApplication démarrée dans IntelliJ IDEA](captures/00-demarrage-intellij.jpg)

## Consulter le tableau de bord

![Tableau de bord EduCompetence avec les indicateurs et les graphiques](captures/01-tableau-de-bord.jpg)

Le tableau présente les effectifs, les écarts au niveau attendu et le taux d’atteinte. Les indicateurs utilisent le dernier résultat de chaque couple apprenant–compétence.

![Rapport du tableau de bord exporté en PDF et ouvert dans Okular](captures/07-export-pdf-tableau-de-bord.jpg)

**Exporter le PDF** télécharge les indicateurs, la progression des apprenants et l’évolution du taux d’atteinte.

## Gérer les apprenants et les compétences

![Liste des apprenants et actions de gestion](captures/02-apprenants.jpg)

La liste confirme l’enregistrement d’un apprenant de démonstration. Elle donne accès à sa fiche, à sa modification et à sa progression.

![Référentiel des compétences de la démonstration](captures/05-competences.jpg)

Chaque compétence possède un code unique et un niveau attendu de 1 à 4.

## Enregistrer une évaluation

![Formulaire de création d’une évaluation](captures/03-evaluation.jpg)

Choisir l’apprenant et la compétence, puis saisir le niveau obtenu et la date. Le serveur valide les valeurs. L’historique conserve plusieurs évaluations pour un même couple.

## Vérifier la progression

![Bilan et historique des évaluations d’un apprenant](captures/04-progression.jpg)

Le bilan compare le dernier niveau obtenu avec le niveau attendu. Les compétences sous l’objectif apparaissent comme **À renforcer**.

![Nouvelle évaluation visible dans l’historique avec MySQL](captures/06-evaluation-enregistree-mysql.jpg)

Sur MySQL 8, la nouvelle évaluation apparaît dans l’historique.
