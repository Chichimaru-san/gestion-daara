# Gestion Daara — Projet d'Examen L2 GL

> Système de gestion d'une école coranique (Daara)  
> Java Swing • Hibernate (JPA) • Architecture MVC

---

## Equipe

| Membre  | Module responsable |
|---------|--------------------|
| Eunice  | Maitre             |
| Jean    | Classe             |
| Hashley | Talibe             |
| Gessy   | Progression        |

---

## Stack technique

| Technologie       | Role                                       |
|-------------------|--------------------------------------------|
| Java 25           | Langage principal                          |
| Java Swing        | Interface graphique (aucune autre lib UI)  |
| Hibernate 7 / JPA | Persistance (pas de JDBC manuel)           |
| PostgreSQL        | Base de donnees                            |
| Maven             | Gestion du projet et des dependances       |
| Lombok            | Generation getters/setters                 |

---

## Prerequis

- JDK 25+
- PostgreSQL installe et demarre
- Maven 3.x
- Eclipse avec plugin Lombok installe

---

## Installation et lancement

### 1. Cloner le depot

```bash
git clone https://github.com/Chichimaru-san/gestion-daara.git
cd gestion-daara
git checkout master
```

### 2. Creer la base de donnees

Dans pgAdmin ou psql :

```sql
CREATE DATABASE db_daara;
```

### 3. Verifier la configuration Hibernate

Fichier : `src/main/resources/hibernate.cfg.xml`

```xml
<property name="hibernate.connection.url">
    jdbc:postgresql://localhost:5432/db_daara
</property>
<property name="hibernate.connection.username">postgres</property>
<property name="hibernate.connection.password">admin@</property>
```

### 4. Compiler et lancer

```bash
# Compiler
mvn clean compile

# Lancer (PowerShell)
mvn exec:java '-Dexec.mainClass=sn.l2gl.hejg.daara.Main'
```

---

## Arborescence du projet

```
gestion-daara/
├── pom.xml
├── README.md
│
└── src/main/
    ├── resources/
    │   ├── hibernate.cfg.xml
    │   └── logo/
    │
    └── java/sn/l2gl/hejg/daara/
        │
        ├── Main.java                              # Point d'entree
        │
        ├── enums/
        │   └── Niveau.java                        # DEBUTANT, INTERMEDIAIRE, AVANCE
        │
        ├── model/
        │   ├── models/                            # Entites JPA
        │   │   ├── Maitre.java                    # [Eunice]
        │   │   ├── Classe.java                    # [Jean]
        │   │   ├── Talibe.java                    # [Hashley]
        │   │   └── Progression.java               # [Gessy]
        │   │
        │   └── dao/                               # Acces base de donnees
        │       ├── Dao.java                       # Interface generique CRUD
        │       ├── MaitreDao.java                 # [Eunice]
        │       ├── ClasseDao.java                 # [Jean]
        │       ├── TalibeDao.java                 # [Hashley]
        │       └── ProgressionDao.java            # [Gessy]
        │
        ├── controller/                            # Logique metier + listeners
        │   ├── MaitreControler.java               # [Eunice]
        │   ├── ClasseController.java              # [Jean]
        │   ├── TalibeController.java              # [Hashley]
        │   └── ProgressionController.java         # [Gessy]
        │
        ├── view/                                  # Interfaces Swing (JPanel)
        │   ├── MaitreView.java                    # [Eunice]
        │   ├── ClasseView.java                    # [Jean]
        │   ├── TalibeView.java                    # [Hashley]
        │   ├── ProgressionView.java               # [Gessy]
        │   ├── AppHibernate.java                  # Test connexion Hibernate
        │   │
        │   └── ui/                                # Composants UI personnalises
        │       ├── UiThemeManager.java            # Gestionnaire de theme
        │       ├── components/
        │       │   ├── CustomBorder.java          # Bordure personnalisee
        │       │   └── CustomButton.java          # Bouton personnalise
        │       └── theme/
        │           └── CustomColors.java          # Palette de couleurs
        │
        ├── exception/                             # Exceptions metier
        │   ├── DaaraException.java                # Exception de base
        │   ├── MaitreIntrouvableException.java    # [Eunice]
        │   ├── MaitreDejaExistantException.java   # [Eunice]
        │   ├── ClasseIntrouvableException.java    # [Jean]
        │   ├── ClasseDejaExistantException.java   # [Jean]
        │   ├── TalibeIntrouvableException.java    # [Hashley]
        │   ├── TalibeDejaExistantException.java   # [Hashley]
        │   ├── ProgressionInvalideException.java  # [Gessy]
        │   └── SuppressionImpossibleException.java
        │
        └── util/
            ├── HibernateUtil.java                 # SessionFactory singleton
            └── CsvExporter.java                   # Export CSV UTF-8
```

---

## Modele de donnees

### Relations entre entites

```
Maitre (1) ──── (N) Classe (1) ──── (N) Talibe (1) ──── (N) Progression
```

### Entites

#### Maitre `[Eunice]` — table : `maitres`

| Attribut   | Type   | Contrainte                       |
|------------|--------|----------------------------------|
| matricule  | String | Cle primaire saisie. Ex : `M001` |
| nomComplet | String | Prenom et nom du maitre          |
| telephone  | String | Numero de contact                |

#### Classe `[Jean]` — table : `classe`

| Attribut | Type   | Contrainte                                |
|----------|--------|-------------------------------------------|
| code     | String | Cle primaire saisie. Ex : `CL-DEB`        |
| libelle  | String | Nom de la classe. Ex : `Halqa debutants`  |
| niveau   | Enum   | DEBUTANT / INTERMEDIAIRE / AVANCE         |
| maitre   | Maitre | @ManyToOne(EAGER) obligatoire             |

#### Talibe `[Hashley]` — table : `talibes`

| Attribut        | Type      | Contrainte                        |
|-----------------|-----------|-----------------------------------|
| matricule       | String    | Cle primaire saisie. Ex : `T0001` |
| prenom          | String    | Prenom du talibe                  |
| nom             | String    | Nom de famille                    |
| dateNaissance   | LocalDate | Date de naissance                 |
| nomTuteur       | String    | Nom du tuteur                     |
| telephoneTuteur | String    | Contact de la famille             |
| classe          | Classe    | @ManyToOne(EAGER) obligatoire     |

#### Progression `[Gessy]` — table : `progressions`

| Attribut       | Type      | Contrainte                          |
|----------------|-----------|-------------------------------------|
| id             | Long      | Cle AUTO-GENEREE (@GeneratedValue)  |
| talibe         | Talibe    | @ManyToOne(EAGER) obligatoire       |
| sourate        | String    | Ex : `Al-Baqara`                    |
| nombreVersets  | int       | Nombre de versets memorises (>= 0)  |
| dateEvaluation | LocalDate | Date de l'evaluation                |
| appreciation   | String    | Ex : `Maitrise complete`            |

---

## Fonctionnalites par module

| Fonctionnalite | Description                                 |
|----------------|---------------------------------------------|
| Lister         | Afficher toutes les entites dans un tableau |
| Rechercher     | Rechercher par cle primaire                 |
| Ajouter        | Inserer une nouvelle entite                 |
| Modifier       | Mettre a jour une entite existante          |
| Supprimer      | Supprimer avec confirmation                 |
| Exporter CSV   | Export via JFileChooser en UTF-8            |

---

## Architecture MVC

```
Vue (View)
  └── Affiche, recupere la saisie, appelle le Controleur
        │
        ▼
Controleur (Controller)
  └── Logique metier, validation, listeners, capture exceptions
        │
        ▼
DAO (Model)
  └── Seul endroit qui utilise Hibernate/Session
```

### Regle importante

```
Vue    → ne parle JAMAIS au DAO directement
DAO    → ne fait QUE parler a Hibernate
Controleur → fait le lien entre Vue et DAO
```

---

## Gestion des exceptions

```
DaaraException (extends RuntimeException)
├── MaitreIntrouvableException
├── MaitreDejaExistantException
├── ClasseIntrouvableException
├── ClasseDejaExistantException
├── TalibeIntrouvableException
├── TalibeDejaExistantException
├── ProgressionInvalideException
└── SuppressionImpossibleException
```

**Flux :**
```
DAO leve l'exception
    → Controleur la capture
        → Vue affiche un JOptionPane d'erreur
```

---

## Notes importantes

- `hbm2ddl.auto=update` → Hibernate cree les tables automatiquement
- `FetchType.EAGER` sur tous les `@ManyToOne` pour eviter `LazyInitializationException`
- Toutes les entites ont un `toString()` pour l'affichage dans les `JComboBox`
- **Ordre d'insertion obligatoire : Maitre → Classe → Talibe → Progression**
- La cle de `Progression` est auto-generee, les autres sont saisies manuellement