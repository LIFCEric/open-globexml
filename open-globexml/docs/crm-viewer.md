# Visualisation CRM

La visualisation CRM permet d'importer localement un compte-rendu metier de depot DGFiP au format XML afin d'afficher le statut du depot GIR / 2259-SD et les anomalies eventuelles. La fonctionnalite est un outil de lecture et de diagnostic : elle n'est pas une etape du workflow de saisie de la declaration.

## Format attendu

Le fichier attendu est un XML simple dont la racine est `crmGir`. Les blocs exploites sont :

- `InformationsCRM` : `CRMdate`, `CRMnom` ;
- `IdentificationDepot` : `SIRENdeclarant`, `FichierDeposeNomInitial`, `ExerciceDeclareDateOuverture`, `ExerciceDeclareDateCloture`, `MessageRefID` ;
- `QualiteDepot` : `ResultatControles`, `DetailsAnomalies`, `NombreAnomalies`, `Anomalie`.

`ResultatControles` est presente dans l'application comme accepte, rejete ou inconnu. Les anomalies sont affichees dans une table avec leur `DocRefID`, leur code et leur descriptif. Un petit catalogue local distingue uniquement quelques codes connus ; il ne pretend pas couvrir l'annexe complete des controles CRM.

## Limites

Open GloBeXML ne fournit aucune garantie de conformite, d'interpretation fiscale, juridique ou comptable du CRM. La lecture affichee aide a comprendre le retour technique ou metier, mais ne remplace pas l'analyse par les equipes competentes ni les procedures officielles de depot.

## Stockage

Le CRM importe reste en session HTTP. Il n'est pas persiste en base de donnees et n'est pas integre au brouillon GIR.

## Confidentialite

Ne commitez jamais de CRM reel, de XML reel ou de GZIP reel dans le depot. Les tests et exemples doivent rester fictifs et anonymises, par exemple avec le SIREN `123456789`.
