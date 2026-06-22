# Formulaire MessageSpec

## Role du bloc

`MessageSpec` porte l'en-tete technique du message GIR. Il identifie le depot, les pays techniques, la periode declaree, le type de message et l'horodatage utilise par le futur fichier XML.

Cette etape ne genere pas encore le XML. Elle prepare un brouillon coherent et pedagogique pour un depot France.

## Champs editables

Le formulaire `/app?step=message-spec` edite :

- `TransmittingCountry`
- `ReceivingCountry`
- `MessageType`
- `MessageTypeIndic`
- `MessageRefId`
- `ReportingPeriod`
- `Timestamp`
- `SendingEntityIN`
- `Contact`
- `Warning`

## Valeurs par defaut

Quand l'utilisateur arrive sur l'etape `MESSAGE_SPEC` et que le bloc est encore vide, l'application applique les valeurs France suivantes sans ecraser une saisie existante :

- `TransmittingCountry = FR`
- `ReceivingCountry = FR`
- `MessageType = GIR`
- `MessageTypeIndic = GIR101`
- `Timestamp = LocalDateTime.now()`

Le service `MessageSpecDefaultsService` expose aussi `applyTechnicalDefaults`, qui renseigne au minimum `MessageType = GIR` et `Timestamp = LocalDateTime.now()` lorsque ces champs sont vides.

## Comportement France

Un depot est considere comme France si `TransmittingCountry` ou `ReceivingCountry` vaut `FR`.

Pour ce cas, la validation reste souple mais ajoute des avertissements si :

- un seul des deux pays techniques vaut `FR` ;
- `MessageRefId` ne commence pas par `FR`.

## Suggestion MessageRefId

La suggestion est construite par `MessageSpecDefaultsService.buildSuggestedFrenchMessageRefId(...)` au format :

```text
FR + YYYY + FR + SIREN_OU_IDSP + suffixe
```

`YYYY` vient de `messageSpec.reportingPeriod`. Le SIREN / IDSP vient du champ applicatif declarant, stocke dans `filingInfo.filingEntity.tin`. Le suffixe actuel est genere au format `DyyyyMMddHHmmss`, par exemple `D20260529143015`.

Si la periode de reporting ou le TIN de l'entite declarante manque, aucune suggestion n'est proposee. L'action ne modifie le brouillon que lorsque l'utilisateur clique explicitement sur le bouton `Utiliser la reference suggeree`.

## Actions POST

`save-step` conserve le mecanisme existant :

```text
POST /app
action=save-step
step=message-spec
```

Cette action bind les champs du formulaire, conserve le brouillon en session, relance la validation du bloc courant, puis redirige vers l'etape `message-spec`.

L'action optionnelle de suggestion est :

```text
POST /app
action=apply-message-ref-suggestion
step=message-spec
```

Elle recalcule la suggestion, renseigne `messageSpec.messageRefId` si possible, conserve le brouillon en session et affiche le message flash `La reference MessageRefId suggeree a ete appliquee.`

## Validations applicatives

| Champ | Obligatoire | Valeur par defaut | Aide utilisateur | Validation |
|---|---:|---|---|---|
| `TransmittingCountry` | Oui | `FR` si bloc vide | Pour un depot en France, la valeur attendue est FR. | 2 caracteres, majuscules pour `MessageSpec`; warning France si incoherent avec `ReceivingCountry`. |
| `ReceivingCountry` | Oui | `FR` si bloc vide | Pour un depot en France, la valeur attendue est FR. | 2 caracteres, majuscules pour `MessageSpec`; warning France si incoherent avec `TransmittingCountry`. |
| `MessageType` | Oui | `GIR` si bloc vide | La seule valeur attendue pour une declaration GIR est GIR. | Doit valoir exactement `GIR`. |
| `MessageTypeIndic` | Oui | `GIR101` si bloc vide | GIR101 pour nouvelles donnees, GIR102 pour correction/suppression, GIR103 pour absence de donnees. | Doit etre `GIR101`, `GIR102` ou `GIR103`. |
| `MessageRefId` | Oui | Aucune | Identifiant unique du message. Pour la France : FR + annee ReportingPeriod + FR + SIREN/IDSP declarant + DyyyyMMddHHmmss. | Obligatoire, warnings si plus de 170 caracteres, caracteres non alphanumeriques, tiret, underscore, espace ou prefixe France incoherent. |
| `ReportingPeriod` | Oui | Aucune | Dernier jour de l'exercice declare. | Obligatoire, warning si l'annee est manifestement trop future. |
| `Timestamp` | Oui | Maintenant si bloc vide | Date et heure de constitution du message. | Obligatoire. |
| `SendingEntityIN` | Non | Aucune | Identifiant technique de l'entite emettrice lorsque disponible. | Nettoyage simple. |
| `Contact` | Non | Aucune | Contact utile pour l'administration ou le suivi du depot. | Trim uniquement. |
| `Warning` | Non | Aucune | Instructions ou precautions particulieres. | Trim uniquement. |

## Normalisation au binding

`FormBindingService.bindMessageSpec` normalise les valeurs codees :

- pays techniques en majuscules ;
- `MessageType` en majuscules ;
- `MessageTypeIndic` en majuscules ;
- `MessageRefId` trimme, sans espaces internes, en majuscules ; les tirets et underscores restent visibles pour la validation ;
- `Contact` et `Warning` trimmes.

## Limites actuelles

- La validation reste pedagogique et ne remplace pas un controle DGFiP complet.
- La suggestion `MessageRefId` utilise un suffixe horodate `DyyyyMMddHHmmss`.
- Le formulaire ne genere pas encore de XML.
- Le SIREN / IDSP est derive du champ declarant mappe vers TIN, sans verification administrative DGFiP.
- Les autres blocs du workflow ne sont pas enrichis dans cette etape.

## Prochaines etapes

- Synchroniser automatiquement `ReportingPeriod` avec la periode du bloc `FilingInfo` lorsque ce choix metier sera stabilise.
- Renforcer les controles France et XSD au moment de la generation XML.
- Ajouter ensuite les vrais formulaires metier pour `FilingInfo` et `GeneralSection` sans modifier le contrat `save-step`.
