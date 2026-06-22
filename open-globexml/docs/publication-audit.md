# Audit prealable avant publication open source

Date de creation : 2026-06-22
Date de mise a jour : 2026-06-22

Ce document formalise les controles effectues et les actions a mener avant l'ouverture publique du depot Open GloBeXML.

## Synthese

Le depot contient une application web Java/Tomcat de preparation technique de declarations GIR / 2259-SD. La structure est globalement saine :

- code applicatif : `src/main/java/` ;
- vues web : `src/main/webapp/` ;
- schemas XSD : `src/main/resources/xsd/` ;
- tests : `src/test/java/` ;
- documentation projet : `docs/`.

Les fichiers PDF de reference OCDE/DGFiP ne sont pas presents dans le depot d'apres la recherche effectuee. Les XSD techniques sont en revanche embarques car ils sont requis pour la validation XML.

## Recherches effectuees

Les recherches suivantes ont ete lancees dans le depot :

| Controle | Termes recherches | Resultat |
|---|---|---|
| Secrets techniques | `api_key`, `OPENAI`, `password`, `secret`, `token`, `bearer`, `authorization` | Aucun secret identifie. Les occurrences de `token` relevent du code JavaScript ou des schemas, pas d'un jeton d'acces. |
| References internes | `Matmut`, `Deloitte`, `Rouen`, `Anne`, `fiscaliste`, `Horizons` | Aucune reference confidentielle identifiee. Les occurrences de type `Anne` correspondent a des mots courants comme `annee`. |
| Donnees reelles connues | `775701477`, `P2_2024`, noms internes connus | Aucune occurrence identifiee. |
| Documents volumineux | `pdf` | Aucun PDF identifie dans le depot. |
| Exemples de SIREN | `123456789`, `SIREN`, `IDSP` | Exemples generiques ou valeurs fictives dans la documentation et les tests. |

## Actions realisees

### 1. Renforcement du `.gitignore`

Le fichier `.gitignore` a ete etendu pour couvrir :

- artefacts Java/Maven : `target/`, `build/`, `bin/`, `*.war`, `*.class` ;
- journaux et fichiers temporaires ;
- fichiers d'environnement et secrets locaux ;
- metadonnees IDE : Eclipse, IntelliJ, VS Code ;
- fichiers GIR generes ou recus : `P2_*.xml`, `*.xml.gz`, `*_CRM_*.xml` ;
- dossiers locaux d'import/export/upload ;
- rapports de tests et couverture.

### 2. Nettoyage partiel des metadonnees IDE

Les fichiers Eclipse suivants ont ete retires du depot :

- `.classpath` ;
- `.project`.

Les fichiers restants sous `.settings/` ne contiennent pas de secret d'apres leur contenu inspecte, mais peuvent etre retires dans un second temps si l'outil de publication le permet. Le `.gitignore` empeche leur reintroduction.

### 3. Documentation des ressources tierces

Le fichier `docs/third-party-resources.md` documente :

- les XSD embarques ;
- les documents a ne pas republier ;
- les precautions de citation ;
- l'absence d'approbation officielle par l'OCDE ou la DGFiP.

### 4. Decision relative aux XSD OCDE

La decision du projet est de conserver les XSD OCDE dans le depot, car ils sont publics, mis a disposition par l'OCDE et necessaires a la validation XML locale.

Les XSD restent traites comme des ressources techniques tierces : leurs mentions d'origine doivent etre conservees, ils ne doivent pas etre modifies sans traçabilite et toute mise a jour doit etre documentee.

## Points restant a traiter avant ouverture publique

### Historique Git

Les recherches dans les commits n'ont pas revele les termes sensibles testes (`secret`, `Matmut`, `775701477`). Cela ne remplace pas un scan complet de secrets sur clone local.

Avant de rendre le depot public, executer localement au moins un des outils suivants :

```bash
gitleaks detect --source . --no-git=false
trufflehog git file://. --only-verified
```

Si un secret ou une donnee confidentielle est retrouve dans l'historique, ne pas simplement supprimer le fichier dans un nouveau commit : il faudra reecrire l'historique avec `git filter-repo` ou BFG Repo-Cleaner, puis regenerer tout secret potentiellement expose.

### Documents officiels

Ne pas ajouter au depot les guides PDF, annexes, formulaires ou captures institutionnelles. Preferer des liens ou references bibliographiques vers les sources officielles.

### Donnees de demonstration

Les exemples actuels utilisent des valeurs generiques telles que `123456789`, `contact@example.test` ou `Open GloBeXML Group`. Conserver cette logique : aucun exemple ne doit utiliser un SIREN reel, un nom de groupe reel, un CRM reel ou un fichier de depot reel.

## Decision provisoire

Le depot peut continuer sa preparation open source sous reserve de :

1. executer un scan local de secrets et d'historique Git ;
2. retirer les derniers fichiers IDE si souhaite ;
3. finaliser les derniers controles de publication GitHub avant passage public.
