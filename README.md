# EduCompetence

Mini-projet Thymeleaf · Option B du cahier des charges Web JEE.

- [Cahier de conception et diagrammes UML](docs/cahier-de-conception.md)
- [Modèle relationnel](docs/modele-relationnel.md)
- [Rapport technique](docs/rapport-technique.pdf)
- [Captures DeskDive de la démonstration](captures/)

## Vérification sur MySQL 8

Créer la base sur MySQL 8 et charger `database/schema.sql`, puis `database/demo.sql`. Le connecteur JDBC du projet fonctionne aussi avec MySQL. Pour le conteneur de démonstration isolé sur la boucle locale, la connexion vérifiée était `jdbc:mariadb://127.0.0.1:33317/educompetence?allowPublicKeyRetrieval=true&sslMode=disable`. Renseigner les identifiants MySQL par variables d’environnement. Utiliser une connexion TLS avec vérification de l’identité du serveur pour une base distante.

Le 23 décembre 2026, la connexion, le tableau de bord, l’enregistrement d’une évaluation, sa consultation dans la progression et l’export PDF ont été vérifiés sur MySQL 8.0.46. La [capture de la progression après enregistrement](captures/06-evaluation-enregistree-mysql.jpg) provient de cette instance.

Application web de suivi des compétences d’apprenants. L’option B du cahier des charges utilise Spring Boot, Spring MVC, Thymeleaf, Bootstrap et Spring Data JPA. Le projet utilise MariaDB Connector/J comme le TP6 local. Le cahier des charges cite MySQL et PostgreSQL. La base de démonstration contient des données fictives. Cette version ajoute Lombok, Spring Security avec comptes MariaDB et mots de passe BCrypt, Chart.js local et les exports OpenPDF.

## Installation

Prérequis : JDK 25, un serveur MariaDB et son client en ligne de commande. Le Maven Wrapper télécharge Maven et les dépendances au premier lancement.

Depuis ce dossier, créer une base dédiée avec un compte administrateur MariaDB :

```sql
CREATE DATABASE educompetence CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'educompetence'@'127.0.0.1' IDENTIFIED BY 'choisir-un-mot-de-passe';
GRANT SELECT, INSERT, UPDATE, DELETE ON educompetence.* TO 'educompetence'@'127.0.0.1';
```

Importer les scripts dans la nouvelle base avec le compte autorisé à créer les tables. Adapter le nom du compte si nécessaire.

```bash
mariadb -u root -p educompetence < database/schema.sql
mariadb -u root -p educompetence < database/demo.sql
```

Pour une base existante qui contient déjà les trois tables pédagogiques, exécuter uniquement `mariadb -u root -p educompetence < database/migrations/002-account.sql`. Les évaluations existantes sont conservées.

Le script `demo.sql` initialise le jeu de démonstration sur un schéma vide. On peut omettre ce script pour commencer avec une base vide.

```bash
export EDU_DB_URL='jdbc:mariadb://127.0.0.1:3306/educompetence'
export EDU_DB_USER='educompetence'
read -rs -p 'Mot de passe MariaDB : ' EDU_DB_PASSWORD
export EDU_DB_PASSWORD
export EDU_ADMIN_USERNAME=admin
read -rs -p 'Premier mot de passe administrateur : ' EDU_ADMIN_PASSWORD
export EDU_ADMIN_PASSWORD
./mvnw spring-boot:run
```

Au premier lancement sur une table de comptes vide, le mot de passe administrateur doit compter au moins 12 caractères et au plus 72 octets UTF-8. Une fois le compte créé, les variables `EDU_ADMIN_*` peuvent être retirées. Le compte est conservé dans MariaDB. L’administrateur crée les autres comptes sous **Comptes**. Les enseignants accèdent aux données pédagogiques et aux rapports. Le formulaire de connexion utilise une session Spring Security.

Sous Windows, utiliser `mvnw.cmd` et définir les mêmes variables dans le terminal. Ouvrir [http://127.0.0.1:8080](http://127.0.0.1:8080).

```bash
./mvnw test
./mvnw package
java -jar target/educompetence-1.0.0.jar
```

## Démonstration

1. Se connecter et ouvrir le tableau de bord et suivre le lien **Salma Bennani**. Sa moyenne actuelle est **2,50 / 4**. DEV-02 est à renforcer avec **2 / 4** obtenus pour **4 / 4** attendus.
2. Filtrer l’historique par DEV-01 pour voir les évaluations successives de niveaux 1 et 3 sur la courbe. Tester l’export PDF individuel et l’export du tableau de bord.
3. Depuis la fiche de Salma, créer une évaluation DEV-02 de niveau 4, avec une date postérieure au 19/10/2026.
4. Vérifier que la moyenne passe à **3,50 / 4**, que DEV-02 atteint son objectif et que le niveau 2 reste dans son historique.
5. Dans **Compétences**, ouvrir DEV-02 puis tenter sa suppression. L’application affiche le motif du refus et conserve ses évaluations.
6. Dans **Apprenants**, ajouter un apprenant fictif, le retrouver avec la recherche, modifier sa filière puis supprimer sa fiche. Sa suppression est autorisée tant qu’il ne possède aucune évaluation.

## Indicateurs

- **Maîtrise moyenne**. Moyenne des derniers résultats des couples apprenant–compétence évalués.
- **Taux d’atteinte**. Part des couples évalués dont le dernier niveau atteint le niveau attendu.
- **Couverture**. Part des couples apprenant–compétence du catalogue qui ont au moins une évaluation.
- **Évolution mensuelle**. Pour chaque mois, comparer le dernier résultat connu de chaque couple à l’objectif actuel. La courbe couvre jusqu’à douze mois et s’arrête à aujourd’hui pour le mois en cours.

L’histogramme répartit les résultats actuels par niveau. Les données des graphiques sont aussi disponibles en tableaux.

## Documents

Les fichiers de soutenance ci-dessous présentent la première version du projet.

- [Cahier de conception, diagrammes UML et modèle relationnel](Livrables/Cahier-de-conception.pdf)
- [Rapport technique](Livrables/Rapport-technique.pdf)
- [Présentation](Livrables/EduCompetence-presentation.pptx)
- [Vidéo de démonstration](Livrables/EduCompetence-demo.mp4)

### Sources et notes de travail

- [Cahier de conception et diagrammes UML](docs/cahier-de-conception.md)
- [Modèle relationnel](docs/modele-relationnel.md)
- [Guide de lecture du code et de préparation à la soutenance](docs/guide-de-lecture.md)
- [Rapport technique du 14 novembre, version de travail](docs/rapport-technique.pdf)

Les contrôleurs se trouvent dans `controller`, les règles métier dans `service`, les requêtes JPA dans `repository` et les vues dans `src/main/resources/templates`. Les deux clés étrangères sont portées par `evaluation`. Les évaluations peuvent être ajoutées, consultées et corrigées. Une correction conserve l’apprenant et la compétence associés. Le bilan courant utilise la date de l’évaluation, puis son identifiant en cas d’égalité.
