# Sauvegarde des formulaires dans le brouillon

## Principe

Les formulaires applicatifs utilisent une action POST générique :

```html
<input type="hidden" name="action" value="save-step">
```

Le contrôleur identifie l'étape courante avec le paramètre `step`, applique le binding du bloc correspondant sur le `GlobeReturn` stocké en session HTTP, relance la validation du bloc courant, stocke les messages en flash session, puis redirige vers `/app?step=...`.

Le brouillon n'est pas réinitialisé pendant cette opération : seul le bloc de l'étape sauvegardée est modifié.

## Services

`FormBindingService` lit les paramètres HTTP et met à jour le modèle Java. Il crée les sous-objets manquants, par exemple `MessageSpec`, `FilingInfo`, `FilingEntity`, `AccountingInfo`, `ReportingPeriod`, `GeneralSection` ou `DocSpec`.

Le binding applique aussi la normalisation applicative des identifiants francais via `FrenchIdentifierService`. Le champ affiche `SIREN / IDSP declarant` est mappe vers `FilingCE/TIN` et renseigne `issuedBy=FR` et `TypeOfTIN=GIR3001` sans creer de balise XML `SIREN`.

Le binding ne valide pas les données et ne fait pas de controle fiscal. La validation reste portée par `GlobeReturnValidationService`.

`FormValueParser` centralise les conversions défensives :

- chaînes vides vers `null` ;
- dates invalides vers `null` ;
- nombres invalides vers `null` ;
- décimales avec virgule française ou point ;
- booléens `true`, `false`, `1`, `0`, `yes`, `no`, `oui`, `non`, `on`.

`BindingResult` indique si des paramètres ont été pris en compte et peut transporter de courts messages de binding vers le contrôleur.

## Champs pris en charge

| Étape workflow | Binding implémenté | Champs principaux | Statut |
|---|---|---|---|
| MESSAGE_SPEC | Oui | En-tête technique | OK |
| FILING_INFO | Oui | Déclarant, groupe, période, comptabilité | OK |
| GENERAL_SECTION | Partiel | DocSpec, RecJurCode, informations générales | Partiel |
| SUMMARY | Non | À venir | À faire |
| JURISDICTION_SECTION | Non | À venir | À faire |
| UTPR_ATTRIBUTION | Non | À venir | À faire |

### MESSAGE_SPEC

Champs sauvegardés :

- `messageSpec.sendingEntityIn`
- `messageSpec.transmittingCountry`
- `messageSpec.receivingCountry`
- `messageSpec.messageType`
- `messageSpec.messageRefId`
- `messageSpec.messageTypeIndic`
- `messageSpec.reportingPeriod`
- `messageSpec.timestamp`
- `messageSpec.contact`
- `messageSpec.warning`

Des alias courts sont acceptés pour les champs principaux, par exemple `transmittingCountry`, `receivingCountry`, `messageType`, `messageRefId`, `messageTypeIndic`, `reportingPeriod`, `timestamp`, `contact` et `warning`.

### FILING_INFO

Champs sauvegardés :

- entité déclarante : nom, SIREN / IDSP declarant mappe vers TIN, pays émetteur du TIN, type de TIN, pays de résidence, rôle ;
- groupe : nom du groupe MNE et informations complémentaires ;
- période : date de début et date de fin ;
- comptabilité : type d'états financiers consolidés, norme comptable, devise ;
- `DocSpec` : `DocTypeIndic`, `DocRefId`, `CorrDocRefId`.

Des alias courts sont acceptés, notamment `filingEntityName`, `filingEntityTin`, `mneGroupName`, `periodStartDate`, `periodEndDate`, `currencyCode`, `docTypeIndic`, `docRefId` et `corrDocRefId`. Le nouveau nom de champ applicatif est `filingInfo.filingEntity.sirenOrIdsp`; l'ancien `filingInfo.filingEntity.tin` reste accepte pour compatibilite.

### GENERAL_SECTION

Le binding est volontairement minimal :

- `generalSection.docSpec.docTypeIndic`
- `generalSection.docSpec.docRefId`
- `generalSection.docSpec.corrDocRefId`
- `generalSection.recipientJurisdictionCodes`
- `recipientJurisdictionCodes`
- `generalSection.unreportedChangesInCorporateStructure`
- `generalSection.additionalInfo`

`recipientJurisdictionCodes` peut être envoyé comme paramètre répété ou comme chaîne séparée par des virgules, par exemple `FR,DE,IT`. Les valeurs sont nettoyées, les entrées vides sont ignorées et les codes sont convertis en majuscules.

Les UPE, CE, entités exclues et changements de structure ne sont pas encore bindés.

## Après sauvegarde

Après `save-step`, l'application :

1. conserve le brouillon mis à jour en session ;
2. valide le bloc courant ;
3. conserve le résultat de validation en flash session ;
4. ajoute le message flash `Les données du bloc ont été enregistrées dans le brouillon.` ;
5. redirige vers l'étape courante.

## Prochaines étapes

- Ajouter les formulaires répétables pour `SUMMARY`.
- Ajouter les formulaires répétables pour `JURISDICTION_SECTION`.
- Ajouter le formulaire d'attribution `UTPR_ATTRIBUTION`.
- Renforcer progressivement la validation applicative selon les règles métier.
- Préparer ensuite la génération XML, sans l'introduire dans cette étape.
