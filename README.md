# Open GloBeXML

**Préparer, contrôler et générer des fichiers XML/GZIP GIR / 2259-SD.**

<p align="center">
  <a href="https://horizons-connectes.com/open-globexml/"><strong>🌐 Page de présentation du projet</strong></a>
  ·
  <a href="#fonctionnalités-principales">Fonctionnalités</a>
  ·
  <a href="#installation-locale">Installation</a>
  ·
  <a href="#contribuer">Contribuer</a>
</p>

Open GloBeXML est une application web Java open source destinée à faciliter la préparation technique de fichiers XML liés à la **GloBE Information Return** et, le cas échéant, au dépôt français **2259-SD**.

Le projet transforme une structure XML complexe en un parcours de saisie plus lisible, contrôlable et auditable. Il s'adresse principalement aux équipes fiscales, consolidation, comptables, informatiques, éditeurs et contributeurs qui souhaitent comprendre, fiabiliser ou améliorer la préparation technique d'un fichier GIR.

> **Important**  
> Open GloBeXML est un projet indépendant, expérimental et non officiel. Il n'est ni développé, ni validé, ni certifié, ni approuvé par l'OCDE, la DGFiP, impots.gouv.fr ou une autre administration fiscale. Il ne fournit aucun conseil fiscal, juridique ou comptable et ne garantit pas l'acceptation d'un fichier par une plateforme de dépôt.

---

## Objectif

Open GloBeXML poursuit trois objectifs simples :

1. **Rendre le format GIR plus accessible**  
   Présenter les principaux blocs déclaratifs sous forme de formulaire et de workflow plutôt que sous la seule forme d'un XML dense.

2. **Limiter les rejets techniques**  
   Aider à détecter les erreurs bloquantes avant export : champs structurants, formats d'identifiants, valeurs énumérées, cohérence des blocs et validation XSD.

3. **Partager un socle ouvert**  
   Proposer une base de code auditable et améliorable par la communauté, sans dépendre d'un outil propriétaire ou d'un traitement manuel opaque.

---

## Fonctionnalités principales

| Fonctionnalité | Description |
|---|---|
| Parcours guidé | Saisie progressive des blocs GIR dans un espace applicatif web. |
| Brouillon de session | Création, modification, validation et navigation dans un brouillon de déclaration. |
| Aides France | Suggestions et contrôles techniques autour des identifiants français, MessageRefId, DocRefId, SIREN / IDSP et valeurs `FR`. |
| Validation applicative | Contrôles de cohérence par bloc et messages orientés utilisateur métier. |
| Validation XSD | Validation du XML généré contre les schémas XSD embarqués. |
| Export XML/GZIP | Génération d'un fichier `.xml.gz` après validation du brouillon et contrôle de taille. |
| Import XML/GZIP | Import d'un fichier `.xml` ou `.gz` existant pour reprise en brouillon modifiable. |
| Visualisation CRM | Import et lecture locale d'un compte-rendu métier DGFiP au format XML, avec synthèse du statut de dépôt et des anomalies. |
| Documentation projet | Documentation des choix de mapping, des ressources tierces et des précautions de publication open source. |

---

## Ce que le projet ne fait pas

Open GloBeXML ne détermine pas :

- l'assujettissement d'un groupe aux règles Pilier 2 ou GloBE ;
- l'existence d'une obligation déclarative ;
- l'entité devant déposer la déclaration ;
- les options, élections ou régimes de protection à retenir ;
- l'exactitude fiscale, juridique ou comptable des montants ;
- l'exhaustivité ou la conformité finale d'une déclaration.

Open GloBeXML ne garantit pas :

- l'acceptation du fichier par une plateforme de dépôt ;
- le passage de tous les contrôles administratifs ou métiers ;
- la conformité d'un dépôt réel ;
- l'absence de correction ou de dépôt complémentaire ultérieur.

Consultez également [`DISCLAIMER.md`](DISCLAIMER.md).

---

## Aperçu technique

Open GloBeXML est une application web Java packagée en WAR.

Technologies principales :

- Java 17 ;
- Maven ;
- Jakarta Servlet ;
- JSP / JSPF ;
- Tomcat 10.x ou environnement compatible Jakarta EE 10 ;
- XML, XSD et GZIP.

Structure principale :

```text
open-globexml/
├── src/main/java/          Code applicatif Java
├── src/main/webapp/        Pages JSP, fragments JSPF et ressources web
├── src/main/resources/xsd/ Schémas XSD utilisés pour la validation XML
├── src/test/java/          Tests et vérifications techniques
├── docs/                   Documentation projet
└── pom.xml                 Configuration Maven
```

---

## Installation locale

### Prérequis

- JDK 17 ou supérieur ;
- Maven ;
- Tomcat 10.x ou serveur compatible Jakarta Servlet 6 ;
- Git.

### Construire l'application

```bash
git clone https://github.com/LIFCEric/open-globexml.git
cd open-globexml/open-globexml
mvn clean package
```

Le WAR généré se trouve ensuite dans :

```text
target/open-globexml-0.war
```

Déployez ce WAR dans Tomcat, puis ouvrez l'application via le contexte correspondant à votre déploiement.

L'espace applicatif principal est exposé sur :

```text
/app
```

---

## Utilisation générale

Le parcours type est le suivant :

1. ouvrir l'application ;
2. créer ou reprendre un brouillon ;
3. compléter les blocs déclaratifs ;
4. utiliser les aides de saisie et suggestions d'identifiants ;
5. lancer les contrôles applicatifs ;
6. corriger les erreurs bloquantes ;
7. exporter le fichier XML/GZIP ;
8. relire le fichier généré avant tout dépôt réel.

L'import d'un XML ou GZIP existant permet également de reprendre un fichier dans un brouillon modifiable.

---

## Ressources XSD et documentation officielle

Le projet embarque trois schémas XSD utilisés comme ressources techniques pour la validation XML :

- `open-globexml/src/main/resources/xsd/GLOBEXML_v1.0.xsd`
- `open-globexml/src/main/resources/xsd/oecdglobetypes_v5.0.xsd`
- `open-globexml/src/main/resources/xsd/isoglobetypes_v1.1.xsd`

La décision du projet est de conserver ces XSD dans le dépôt, car ils sont publics, mis à disposition par l'OCDE et nécessaires à la validation XML locale. Ils restent toutefois des ressources techniques tierces : leurs mentions d'origine doivent être conservées et toute mise à jour doit être documentée.

Les guides officiels, formulaires, annexes, captures de plateformes, logos institutionnels et publications administratives ne doivent pas être republies dans ce dépôt sans vérification préalable des droits de redistribution.

Voir :

- [`NOTICE.md`](NOTICE.md)
- [`docs/third-party-resources.md`](open-globexml/docs/third-party-resources.md)

---

## Documentation utile

| Fichier | Objet |
|---|---|
| [`CHANGELOG.md`](CHANGELOG.md) | Historique des modifications notables et préparation des futures releases. |
| [`DISCLAIMER.md`](DISCLAIMER.md) | Limites du projet, absence de conseil fiscal et absence de garantie de dépôt. |
| [`NOTICE.md`](NOTICE.md) | Mentions projet, ressources tierces, absence d'approbation officielle. |
| [`SECURITY.md`](SECURITY.md) | Politique de signalement des vulnérabilités et anomalies sensibles. |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | Règles de contribution, style, données fictives, pull requests. |
| [`docs/publication-audit.md`](open-globexml/docs/publication-audit.md) | Audit préalable avant publication open source. |
| [`docs/third-party-resources.md`](open-globexml/docs/third-party-resources.md) | Ressources tierces, XSD et documents à ne pas republier. |

---

## Sécurité et confidentialité

Ne commitez jamais :

- secrets, clés API, mots de passe, certificats ou fichiers `.env` ;
- données fiscales, comptables, déclaratives ou personnelles réelles ;
- fichiers XML/GZIP issus d'un dépôt réel ;
- retours CRM réels ;
- captures de plateformes de dépôt ou d'habilitations ;
- documents confidentiels, internes, clients, fiscalistes ou administratifs.

Pour signaler une vulnérabilité ou une fuite de donnée, consultez [`SECURITY.md`](SECURITY.md). N'ouvrez pas d'issue publique contenant des détails exploitables ou des données sensibles.

---

## Contribuer

Les contributions sont bienvenues, notamment sur :

- les contrôles applicatifs ;
- la validation XML/XSD ;
- l'ergonomie du parcours de saisie ;
- les aides contextuelles ;
- la documentation fonctionnelle ;
- les tests ;
- le mapping entre modèle Java, formulaire et XSD ;
- la sécurité du traitement XML et GZIP.

Avant toute contribution, lire [`CONTRIBUTING.md`](CONTRIBUTING.md).

---

## Licence

Open GloBeXML est distribué sous licence **Apache License, Version 2.0**.

Voir [`LICENSE`](LICENSE).

---

## Statut du projet

Open GloBeXML est actuellement un projet expérimental.

Les priorités de stabilisation sont :

- compléter les tests applicatifs ;
- documenter davantage le mapping entre formulaires et XSD ;
- maintenir une veille sur les versions et conditions de réutilisation des XSD ;
- renforcer les contrôles de sécurité sur l'import XML/GZIP ;
- préparer des releases versionnées ;
- enrichir la documentation utilisateur.

---

## Avertissement final

Open GloBeXML aide à préparer un fichier technique. Il ne remplace ni l'analyse fiscale, ni la revue comptable, ni la validation juridique, ni les procédures officielles de dépôt.

L'utilisateur reste seul responsable des données saisies, du fichier généré, de sa conformité et de son dépôt effectif auprès de l'administration compétente.
