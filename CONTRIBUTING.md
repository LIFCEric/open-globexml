# Contribuer à Open GloBeXML

Merci de votre intérêt pour Open GloBeXML.

Open GloBeXML est un projet open source indépendant destiné à faciliter la préparation technique, le contrôle et l'export de fichiers XML/GZIP liés à la GloBE Information Return et, le cas échéant, au dépôt français 2259-SD.

Les contributions sont bienvenues lorsqu'elles améliorent la robustesse technique, la lisibilité, la documentation, les contrôles, l'ergonomie ou la maintenabilité du projet.

## Règles essentielles

Avant de contribuer, merci de respecter les principes suivants :

- ne jamais ajouter de clé API, secret, mot de passe, jeton, certificat, fichier `.env` ou configuration locale sensible ;
- ne jamais ajouter de données fiscales, comptables, déclaratives ou personnelles réelles ;
- ne jamais ajouter de fichier XML/GZIP issu d'un dépôt réel, ni de compte-rendu métier ou CRM réel ;
- ne jamais ajouter de document confidentiel, interne, client, fiscaliste, entreprise ou administration ;
- utiliser uniquement des exemples fictifs, anonymes et non rattachables à une entité réelle ;
- ne pas ajouter de guides PDF, formulaires, annexes ou captures de plateformes officielles sans vérification préalable des droits de redistribution ;
- ne pas utiliser de logo ou d'identité graphique institutionnelle ;
- ne pas présenter Open GloBeXML comme un outil officiel, certifié, validé ou approuvé par l'OCDE, la DGFiP ou une administration fiscale.

## Licence des contributions

Le projet est distribué sous licence Apache License, Version 2.0.

Sauf indication explicite contraire de votre part, toute contribution soumise au projet est proposée sous les mêmes conditions de licence que le projet, conformément à la section 5 de la licence Apache 2.0.

En contribuant, vous confirmez que :

- vous disposez des droits nécessaires pour soumettre votre contribution ;
- votre contribution ne contient pas de code, document, donnée ou ressource que vous n'avez pas le droit de partager ;
- votre contribution ne contient pas d'information confidentielle ou sensible ;
- votre contribution ne crée pas de confusion sur le caractère indépendant et non officiel du projet.

## Périmètre des contributions attendues

Les contributions les plus utiles concernent notamment :

- correction de bugs applicatifs ;
- amélioration des contrôles de cohérence ;
- amélioration de la validation XML/XSD ;
- amélioration du parcours de saisie ;
- ajout d'aides contextuelles ou de documentation fonctionnelle ;
- clarification du mapping entre modèle Java, formulaire et XSD ;
- amélioration des tests ;
- refactorisation technique raisonnable ;
- amélioration de l'accessibilité et de l'ergonomie ;
- documentation des limites, hypothèses et cas d'usage.

Les contributions qui déterminent une position fiscale, donnent un conseil fiscal individualisé ou prétendent garantir la conformité d'une déclaration ne sont pas adaptées au projet.

## Structure du dépôt

La structure de référence est la suivante :

```text
open-globexml/
├── src/main/java/          Code applicatif Java
├── src/main/webapp/        Pages JSP, fragments JSPF et ressources web
├── src/main/resources/xsd/ Schémas XSD utilisés pour la validation XML
├── src/test/java/          Tests et vérifications techniques
├── docs/                   Documentation projet
└── pom.xml                 Configuration Maven
```

Merci de conserver cette séparation :

- le code applicatif dans `src/main/java/` ;
- les vues et composants web dans `src/main/webapp/` ;
- la documentation dans `docs/` ;
- les exemples fictifs dans un dossier dédié si des exemples sont ajoutés ultérieurement ;
- les ressources tierces uniquement lorsqu'elles sont nécessaires et juridiquement redistribuables.

## Environnement technique

Le projet est une application web Java packagée en WAR.

Environnement cible :

- Java 17 ;
- Maven ;
- Jakarta Servlet ;
- Tomcat 10.x ou environnement compatible Jakarta EE 10 ;
- JSP/JSPF pour les vues applicatives.

Pour travailler localement :

```bash
cd open-globexml
mvn clean package
```

Lorsque des tests ou vérifications dédiées sont ajoutés, ils doivent pouvoir être lancés de manière reproductible, idéalement via Maven.

## Style de code

Merci de privilégier :

- du Java simple, lisible et maintenable ;
- des noms explicites pour les classes, méthodes et champs ;
- une séparation claire entre modèle, services, contrôleurs et vues ;
- des messages de validation compréhensibles par un utilisateur métier ;
- des contrôles défensifs sur les entrées utilisateur ;
- une génération XML déterministe et traçable ;
- des commentaires utiles uniquement lorsque le code n'est pas suffisamment explicite.

Éviter :

- les dépendances inutiles ;
- la logique fiscale non documentée ;
- les corrections ponctuelles non généralisables ;
- les valeurs codées en dur sans justification ;
- les données réelles dans les tests ;
- les modifications massives de formatage sans raison fonctionnelle.

## Documentation

Toute contribution fonctionnelle doit, lorsque c'est pertinent, mettre à jour la documentation associée.

Exemples :

- une modification de champ ou de formulaire doit être documentée dans `docs/` ;
- une modification de règle de validation doit expliquer la source ou l'hypothèse ;
- une modification liée aux XSD doit préciser la version concernée ;
- une limitation connue doit être documentée plutôt que masquée.

La documentation doit rester prudente : elle peut expliquer une fonctionnalité ou une règle technique, mais ne doit pas fournir de conseil fiscal individualisé.

## Ressources tierces et XSD

Les fichiers XSD embarqués sont des ressources techniques tierces utilisées pour la validation XML.

Avant toute modification, remplacement ou ajout de ressource tierce :

- vérifier la source officielle ;
- conserver les notices et mentions d'origine ;
- documenter la version utilisée ;
- éviter toute modification silencieuse ;
- ne pas ajouter de PDF officiel, guide, formulaire, annexe ou capture sans nécessité et vérification des droits ;
- mettre à jour `docs/third-party-resources.md` si nécessaire.

## Données de test et exemples

Les tests et exemples doivent utiliser exclusivement des données fictives.

Sont acceptables :

- `123456789` comme identifiant générique de démonstration ;
- `contact@example.test` ;
- `Open GloBeXML Group` ;
- des montants ou dates artificiels construits pour tester une règle.

Sont interdits :

- SIREN ou IDSP réels ;
- noms de groupes réels ;
- fichiers de dépôt réels ;
- retours CRM réels ;
- données clients, internes, fiscales ou comptables ;
- captures d'écran contenant des informations de dépôt ou d'habilitation.

## Soumettre une contribution

Processus recommandé :

1. ouvrir ou consulter une issue décrivant le besoin ;
2. créer une branche dédiée à la modification ;
3. effectuer une modification ciblée ;
4. ajouter ou mettre à jour les tests et la documentation ;
5. vérifier localement la compilation ;
6. ouvrir une pull request claire et limitée à un sujet principal.

La pull request doit indiquer :

- l'objectif de la modification ;
- les fichiers ou blocs fonctionnels concernés ;
- les contrôles effectués ;
- les limites éventuelles ;
- les impacts sur la documentation, les XSD ou les exemples ;
- la confirmation qu'aucune donnée réelle ou confidentielle n'a été ajoutée.

## Checklist avant pull request

Avant de proposer une pull request, vérifier :

- [ ] le projet compile localement ;
- [ ] aucune clé, secret ou configuration locale n'est ajoutée ;
- [ ] aucune donnée réelle ou confidentielle n'est ajoutée ;
- [ ] aucun PDF officiel ou document institutionnel n'est ajouté sans vérification ;
- [ ] les exemples sont fictifs ;
- [ ] la documentation est mise à jour si nécessaire ;
- [ ] les modifications restent cohérentes avec `NOTICE.md` et `DISCLAIMER.md` ;
- [ ] les fichiers générés, exports, imports, logs et artefacts de build ne sont pas committés.

## Signalement de faille ou anomalie sensible

Ne pas publier dans une issue publique les détails exploitables d'une faille de sécurité, d'une fuite de donnée, d'un secret ou d'une anomalie pouvant exposer des informations sensibles.

Dans l'attente d'un fichier `SECURITY.md` dédié, privilégier un signalement privé au mainteneur du dépôt. Si aucun canal privé n'est disponible, ouvrir une issue publique très générale, sans détail exploitable, pour demander l'ouverture d'un canal de signalement privé.

## Rappel important

Open GloBeXML est un outil technique expérimental.

Une contribution au projet ne doit jamais laisser entendre que le logiciel :

- fournit un conseil fiscal, juridique ou comptable ;
- garantit l'acceptation d'un fichier par une plateforme de dépôt ;
- garantit la conformité d'une déclaration ;
- est validé ou approuvé par une administration fiscale ou une organisation internationale.
