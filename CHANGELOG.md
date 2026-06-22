# Changelog

Toutes les modifications notables d'Open GloBeXML seront documentées dans ce fichier.

Le format s'inspire de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), et le projet a vocation à suivre une logique de versionnement sémantique lorsque les premières releases publiques seront créées.

## [Unreleased]

### À venir

- Stabilisation du cycle de releases publiques.
- Veille sur les versions et conditions de réutilisation des XSD embarqués.
- Amélioration de la couverture de tests.
- Renforcement progressif des contrôles de sécurité sur l'import XML/GZIP.
- Enrichissement de la documentation utilisateur et développeur.

## [0.1.0] - 2026-06-22

### Ajouté

- Application web Java/Tomcat de préparation technique de fichiers GIR / 2259-SD.
- Page de présentation publique du projet Open GloBeXML.
- Workflow applicatif de saisie par blocs déclaratifs.
- Gestion d'un brouillon de déclaration en session.
- Saisie et contrôle des principaux blocs GIR : `MessageSpec`, `FilingInfo`, `GeneralSection`, `Summary`, `JurisdictionSection` et `UTPRAttribution`.
- Suggestions techniques pour certains identifiants français, notamment `MessageRefId`, `DocRefId`, SIREN / IDSP et valeurs `FR`.
- Validation applicative par bloc et validation globale du brouillon.
- Génération d'un XML GIR à partir du brouillon.
- Validation du XML généré contre les schémas XSD embarqués.
- Compression GZIP et téléchargement d'un fichier `.xml.gz`.
- Contrôle de taille du fichier XML avant compression.
- Import d'un fichier `.xml` ou `.gz` existant pour reprise en brouillon modifiable.
- Documentation technique et fonctionnelle dans `docs/`.
- Documentation des ressources tierces et précautions de redistribution.
- Décision documentée de conserver les XSD OCDE embarqués comme ressources techniques tierces publiques nécessaires à la validation XML locale.
- Audit préalable avant publication open source.
- Licence Apache License, Version 2.0.
- Fichiers de gouvernance open source : `README.md`, `NOTICE.md`, `DISCLAIMER.md`, `CONTRIBUTING.md`, `SECURITY.md`.

### Sécurité

- Ajout d'un `.gitignore` renforcé pour exclure les artefacts de build, fichiers locaux, secrets, exports XML/GZIP, CRM et fichiers temporaires.
- Documentation des règles de confidentialité applicables aux contributions.
- Politique de signalement des vulnérabilités et anomalies sensibles.
- Limitation de taille à l'import XML/GZIP.
- Lecture bornée des fichiers importés.
- Validation XML avec désactivation des accès externes DTD et schémas.

### Modifié

- Déclaration de la licence Apache 2.0 dans le `pom.xml` Maven.
- Nettoyage partiel des métadonnées IDE du dépôt.
- Structuration du dépôt autour du code applicatif, des vues web, des XSD, des tests et de la documentation.

### Notes

- Cette version correspond à l'état initial de préparation open source du projet.
- Le projet reste expérimental et non officiel.
- Open GloBeXML ne fournit pas de conseil fiscal, juridique ou comptable.
- Open GloBeXML ne garantit pas l'acceptation d'un fichier par une plateforme de dépôt.
