# Gestion Daara — Projet L2 GL

Application de bureau Java pour la gestion d'une école coranique (Daara).

## Stack technique

- Java 25
- Java Swing (interface graphique)
- Hibernate 7 / Jakarta JPA (accès base de données)
- PostgreSQL (base de données)
- Maven (gestion du projet)
- Lombok (génération getters/setters)
- Architecture MVC

## Prérequis

- JDK 25+
- PostgreSQL installé et démarré
- Maven 3.x
- Eclipse avec plugin Lombok installé

## Configuration base de données

1. Démarrer PostgreSQL
2. Créer la base de données :
```sql
CREATE DATABASE db_daara;
```
3. Vérifier les identifiants dans `src/main/resources/hibernate.cfg.xml` :
   - URL : `jdbc:postgresql://localhost:5432/db_daara`
   - Utilisateur : `postgres`
   - Mot de passe : `admin@`

## Lancer le projet

```bash
# Compiler
mvn clean compile

# Lancer l'application (PowerShell)
mvn exec:java '-Dexec.mainClass=sn.l2gl.hejg.daara.Main'
```

## Arborescence du projet

```
gestion-daara/
├── pom.xml
├── README.md
│
└── src/
    └── main/
        ├── resources/
        │   └── hibernate.cfg.xml          # Configuration Hibernate + PostgreSQL
        │
        └── java/
            └── sn/l2gl/hejg/daara/
                │
                ├── Main.java              # Point d'entrée de l'application
                │
                ├── model/
                │   ├── models/            # Entités JPA (tables BDD)
                │   │   ├── Maitre.java
                │   │   ├── Classe.java
                │   │   ├── Talibe.java
                │   │   └── Progression.java
                │   │
                │   └── dao/               # Accès base de données (CRUD)
                │       ├── MaitreDao.java
                │       ├── ClasseDao.java
                │       ├── TalibeDao.java
                │       └── ProgressionDao.java
                │
                ├── controller/            # Logique métier + listeners
                │   ├── MaitreController.java
                │   ├── ClasseController.java
                │   ├── TalibeController.java
                │   └── ProgressionController.java
                │
                ├── view/                  # Interfaces Swing (JPanel)
                │   ├── MaitreView.java
                │   ├── ClasseView.java
                │   ├── TalibeView.java
                │   └── ProgressionView.java
                │
                ├── exception/             # Exceptions personnalisées
                │   ├── DaaraException.java
                │   ├── MaitreIntrouvableException.java
                │   ├── MaitreDejaExistantException.java
                │   ├── ClasseIntrouvableException.java
                │   ├── ClasseDejaExistanteException.java
                │   ├── TalibeIntrouvableException.java
                │   ├── TalibeDejaExistantException.java
                │   ├── ProgressionInvalideException.java
                │   └── SuppressionImpossibleException.java
                │
                └── util/                  # Utilitaires
                    ├── HibernateUtil.java
                    └── CsvExporter.java
```

## Entités et relations

```
Maitre (1) ──── (N) Classe (1) ──── (N) Talibe (1) ──── (N) Progression
```

| Entité      | Clé primaire       | Type clé     |
|-------------|--------------------|--------------|
| Maitre      | matricule (ex: M001)  | Manuelle     |
| Classe      | code (ex: CL-DEB)     | Manuelle     |
| Talibe      | matricule (ex: T0001) | Manuelle     |
| Progression | id                    | Auto-générée |

## Fonctionnalités par entité

Chaque entité dispose de :
- Lister tout
- Rechercher
- Ajouter
- Modifier
- Supprimer
- Exporter en CSV

## Gestion des exceptions

```
DaaraException (extends RuntimeException)
├── MaitreIntrouvableException
├── MaitreDejaExistantException
├── ClasseIntrouvableException
├── ClasseDejaExistanteException
├── TalibeIntrouvableException
├── TalibeDejaExistantException
├── ProgressionInvalideException
└── SuppressionImpossibleException
```

**Flux :** DAO lève l'exception → Contrôleur la capture → Vue affiche un `JOptionPane`

## Répartition du travail

| Membre | Entité responsable |
|--------|--------------------|
| Gevy   | Progression        |
| ...    | Talibe             |
| ...    | Classe             |
| ...    | Maitre             |
