# Gestion Daara — État des branches

---

## ❌ Problèmes identifiés par branche

### 🌿 Branche `chichimaru` — Classe + Talibe
**Problèmes :**
- `Dao.java` → un seul fichier DAO pour tout ? Il faut `ClasseDao.java` ET `TalibeDao.java` séparément
- Pas de dossier `exception/` → manque `ClasseIntrouvableException`, `ClasseDejaExistanteException`, `TalibeIntrouvableException`, `TalibeDejaExistantException`
- Pas de dossier `view/` → manque `ClasseView.java` et `TalibeView.java`
- Pas de dossier `controller/` → manque `ClasseController.java` et `TalibeController.java`

**Ce qui est bien :**
- ✅ `Classe.java` et `Talibe.java` dans `model/models/`
- ✅ `hibernate.cfg.xml` présent

---

### 🌿 Branche `eunice` — Maitre
**Problèmes :**
- `Dao.java` → doit s'appeler `MaitreDao.java`
- Pas de dossier `exception/` → manque `MaitreIntrouvableException`, `MaitreDejaExistantException`
- Pas de dossier `view/` → manque `MaitreView.java`
- Pas de dossier `controller/` → manque `MaitreController.java`

**Ce qui est bien :**
- ✅ `Maitre.java` dans `model/models/`
- ✅ `hibernate.cfg.xml` présent

---

### 🌿 Branche `jean` — ???
**Problèmes :**
- Aucune entité créée dans `model/models/` → le dossier n'existe même pas !
- `Dao.java` générique → ne correspond à aucune entité précise
- Pas de dossier `exception/`, `view/`, `controller/`
- Branche quasiment vide — travail non commencé

---

### 🌿 Branche `gessy` (Gevy) — Progression
**Problèmes :**
- Package incorrect : `sn.l2gl.hejg.daara.hibernate` → doit être `sn.l2gl.hejg.daara`
- Pas encore de `view/`, `controller/`, `exception/` poussés sur la branche
- Mais le travail est fait localement ✅

**Ce qui est bien :**
- ✅ `Progression.java` dans `model/models/`
- ✅ `HibernateUtil.java` dans `util/`
- ✅ `hibernate.cfg.xml` présent

---

## ✅ Arborescence CORRECTE attendue pour chaque branche

Chaque membre doit avoir **exactement** cette structure pour son entité :

### Exemple pour `eunice` (Maitre) :
```
src/main/
├── resources/
│   └── hibernate.cfg.xml
│
└── java/sn/l2gl/hejg/daara/       ← package de base OBLIGATOIRE
    ├── Main.java
    │
    ├── model/
    │   ├── models/
    │   │   └── Maitre.java         ← entité JPA
    │   └── dao/
    │       └── MaitreDao.java      ← CRUD Hibernate
    │
    ├── controller/
    │   └── MaitreController.java   ← logique métier
    │
    ├── view/
    │   └── MaitreView.java         ← interface Swing
    │
    ├── exception/
    │   ├── DaaraException.java
    │   ├── MaitreIntrouvableException.java
    │   ├── MaitreDejaExistantException.java
    │   └── SuppressionImpossibleException.java
    │
    └── util/
        └── HibernateUtil.java
```

### Exemple pour `chichimaru` (Classe + Talibe) :
```
src/main/
├── resources/
│   └── hibernate.cfg.xml
│
└── java/sn/l2gl/hejg/daara/
    ├── Main.java
    │
    ├── model/
    │   ├── models/
    │   │   ├── Classe.java
    │   │   └── Talibe.java
    │   └── dao/
    │       ├── ClasseDao.java      ← PAS Dao.java !
    │       └── TalibeDao.java      ← PAS Dao.java !
    │
    ├── controller/
    │   ├── ClasseController.java
    │   └── TalibeController.java
    │
    ├── view/
    │   ├── ClasseView.java
    │   └── TalibeView.java
    │
    ├── exception/
    │   ├── DaaraException.java
    │   ├── ClasseIntrouvableException.java
    │   ├── ClasseDejaExistanteException.java
    │   ├── TalibeIntrouvableException.java
    │   ├── TalibeDejaExistantException.java
    │   └── SuppressionImpossibleException.java
    │
    └── util/
        └── HibernateUtil.java
```

---

## 🚨 Règles IMPORTANTES à respecter

### 1. Le package de base est OBLIGATOIRE
```java
// ✅ CORRECT
package sn.l2gl.hejg.daara.model.models;

// ❌ FAUX (branche gessy)
package sn.l2gl.hejg.daara.hibernate.model.models;
```

### 2. Nommer les DAO par entité
```
// ✅ CORRECT
MaitreDao.java
ClasseDao.java
TalibeDao.java
ProgressionDao.java

// ❌ FAUX (toutes les branches)
Dao.java  ← trop générique, on ne sait pas à quelle entité ça correspond
```

### 3. Chaque DAO doit avoir ces méthodes
```java
public void ajouter(Entite e)
public void modifier(Entite e)
public void supprimer(String id)
public List<Entite> listerTout()
public Optional<Entite> rechercherParId(String id)
```

### 4. Les exceptions héritent de DaaraException
```java
// DaaraException hérite de RuntimeException
public class DaaraException extends RuntimeException { ... }

// Toutes les autres héritent de DaaraException
public class MaitreIntrouvableException extends DaaraException { ... }
public class MaitreDejaExistantException extends DaaraException { ... }
```

### 5. Architecture MVC stricte
```
Vue        → affiche uniquement, ne touche JAMAIS à Hibernate
Contrôleur → capture les exceptions, appelle le DAO
DAO        → seul endroit qui utilise Hibernate/Session
```

---

## 📋 Checklist par membre

| Tâche | eunice | chichimaru | jean | gessy |
|-------|--------|------------|------|-------|
| Entité JPA (`model/models/`) | ✅ | ✅ | ❌ | ✅ |
| DAO bien nommé (`XxxDao.java`) | ❌ | ❌ | ❌ | ✅ |
| Exceptions (`exception/`) | ❌ | ❌ | ❌ | ✅ |
| Vue Swing (`view/`) | ❌ | ❌ | ❌ | ✅ |
| Contrôleur (`controller/`) | ❌ | ❌ | ❌ | ❌ |
| Package correct | ✅ | ✅ | ✅ | ❌ |
| HibernateUtil | ❌ | ❌ | ❌ | ✅ |
