# Politique de sécurité - Open GloBeXML

Merci de contribuer à la sécurité d'Open GloBeXML.

Open GloBeXML est un projet open source indépendant et expérimental destiné à faciliter la préparation technique, le contrôle et l'export de fichiers XML/GZIP liés à la GloBE Information Return et, le cas échéant, au dépôt français 2259-SD.

Ce document explique comment signaler une vulnérabilité, une fuite de donnée, un secret commité ou toute anomalie sensible.

## Versions supportées

Tant que le projet n'a pas encore de cycle de publication stabilisé, seule la branche principale du dépôt est considérée comme activement maintenue.

| Version / branche | Support sécurité |
|---|---|
| `master` | Oui, dans la limite des capacités du projet |
| Dernière release publique, lorsqu'elle existera | Oui, si elle est encore documentée comme supportée |
| Branches anciennes, forks ou déploiements modifiés | Non garanti |

Les utilisateurs doivent vérifier qu'ils utilisent une version adaptée à la période déclarative, aux schémas XML applicables et à leur environnement de déploiement.

## Ce qu'il faut signaler

Merci de signaler de manière responsable toute anomalie susceptible d'avoir un impact sur la sécurité, notamment :

- exposition, fuite ou commit accidentel de clé API, mot de passe, jeton, certificat, fichier `.env` ou secret ;
- présence de données fiscales, comptables, déclaratives, personnelles ou confidentielles réelles dans le dépôt ;
- vulnérabilité liée à l'import de fichiers XML ou GZIP ;
- contournement de limite de taille, décompression excessive ou risque de déni de service ;
- vulnérabilité XML, notamment XXE, accès externe non souhaité, injection ou lecture de ressource locale ;
- faille XSS, injection HTML ou JavaScript dans les vues JSP/JSPF ;
- injection de contenu dans le XML généré ;
- écriture, lecture ou suppression de fichier non prévue ;
- dépendance vulnérable ayant un impact direct sur le projet ;
- problème permettant de tromper l'utilisateur sur le caractère non officiel du projet ou sur la portée des contrôles.

## Ce qui n'entre généralement pas dans le périmètre sécurité

Les sujets suivants peuvent être importants, mais doivent plutôt être signalés comme bug, demande d'amélioration ou question fonctionnelle :

- désaccord sur une règle fiscale, juridique ou comptable ;
- demande de conseil fiscal individualisé ;
- absence de garantie d'acceptation par une plateforme de dépôt ;
- erreur de saisie utilisateur ;
- problème provenant exclusivement d'un fork ou d'un déploiement fortement modifié ;
- vulnérabilité d'une dépendance sans impact exploitable connu sur Open GloBeXML.

## Comment signaler une vulnérabilité

Ne publiez pas les détails exploitables dans une issue publique, une pull request publique ou un commentaire public.

Méthode recommandée :

1. utiliser le mécanisme privé de signalement de vulnérabilité GitHub, si disponible sur le dépôt ;
2. à défaut, contacter le mainteneur du dépôt par un canal privé ;
3. si aucun canal privé n'est disponible, ouvrir une issue publique très générale, sans preuve de concept exploitable ni donnée sensible, pour demander l'ouverture d'un canal privé.

Le signalement doit idéalement contenir :

- un résumé clair du problème ;
- les fichiers, composants ou endpoints concernés ;
- les étapes minimales de reproduction ;
- l'impact potentiel ;
- une preuve de concept réduite, si nécessaire, utilisant uniquement des données fictives ;
- la version, le commit ou la branche concerné ;
- toute proposition de correction, si disponible.

## Données à ne jamais transmettre

Même dans un signalement privé, évitez de transmettre :

- fichiers XML/GZIP réels ;
- retours CRM réels ;
- données fiscales, comptables, personnelles ou déclaratives réelles ;
- SIREN, IDSP, identifiants, noms de groupe ou coordonnées rattachables à une entité réelle ;
- captures d'écran de plateformes de dépôt, habilitations ou espaces administratifs ;
- secrets actifs ou identifiants encore valides.

Utilisez des exemples minimaux, fictifs et anonymes.

Si un secret réel a été exposé, considérez-le comme compromis : révoquez-le, remplacez-le et vérifiez les journaux d'utilisation concernés.

## Traitement attendu

Les mainteneurs feront leurs meilleurs efforts pour :

- accuser réception du signalement ;
- qualifier le périmètre et la sévérité ;
- demander des précisions si nécessaire ;
- préparer une correction ou une mesure de réduction du risque ;
- éviter la divulgation publique avant correction lorsque le risque est significatif ;
- créditer le signalement lorsque le déclarant le souhaite et que cela est approprié.

Le projet étant expérimental et maintenu de manière ouverte, aucun délai contractuel de correction ou de support n'est garanti.

## Sécurité du traitement XML

Les contributions relatives au traitement XML doivent être particulièrement prudentes.

Le projet comporte déjà certaines protections, notamment :

- limites de taille à l'import ;
- lecture bornée des fichiers importés ;
- validation XSD ;
- désactivation des accès externes DTD et schémas dans la validation XML ;
- résolution contrôlée des XSD depuis le classpath.

Toute modification de l'import XML, de la décompression GZIP, de la validation XSD ou de la génération XML doit préserver ou renforcer ces protections.

## Contributions de sécurité

Les correctifs de sécurité sont bienvenus.

Pour une correction sensible :

- privilégier une discussion privée avant d'ouvrir une pull request publique ;
- ne pas inclure de données réelles ;
- ajouter un test ou une vérification technique lorsque c'est possible ;
- documenter le risque corrigé sans fournir de détails exploitables inutiles ;
- vérifier que la correction reste cohérente avec `NOTICE.md`, `DISCLAIMER.md` et `CONTRIBUTING.md`.

## Secret ou donnée sensible déjà commité

Si un secret, une donnée réelle ou un fichier confidentiel a déjà été commité :

1. ne pas se limiter à un commit de suppression ;
2. révoquer ou remplacer immédiatement le secret concerné ;
3. évaluer si l'historique Git doit être nettoyé avec un outil adapté ;
4. vérifier les forks, clones, artefacts, caches et journaux ;
5. documenter la mesure prise de manière prudente, sans répéter l'information sensible.

## Rappel sur la portée du projet

Open GloBeXML est un outil technique expérimental.

La sécurité du logiciel ne garantit pas :

- l'exactitude fiscale, juridique ou comptable d'une déclaration ;
- l'acceptation du fichier par une plateforme de dépôt ;
- l'absence de contrôles administratifs, fonctionnels ou métiers ;
- la conformité d'un dépôt réel ;
- l'approbation du projet par l'OCDE, la DGFiP ou une administration fiscale.

L'utilisateur demeure responsable de ses données, de ses vérifications et de son dépôt effectif.
