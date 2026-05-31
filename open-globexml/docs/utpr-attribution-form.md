# Formulaire UTPRAttribution

## Role du bloc

Le bloc `UTPRAttribution` correspond a l'element repetable
`GLOBEBody/UTPRAttribution` de la declaration GloBE. Il porte l'attribution de
l'impot complementaire au titre de la RBII / UTPR et reste distinct des calculs
UTPR presents dans les sections juridictionnelles.

## Structure XSD couverte

Cette iteration couvre la structure de `UTPRAttributionType` :

- `DocSpec`, porte par l'extension de l'element `UTPRAttribution`.
- `RecJurCode`, repetable.
- `Attribution`, repetable.
- `AdditionalDataPoint`, repetable et optionnel.

Chaque ligne `Attribution` expose les elements XSD suivants :

- `ResCountryCode`.
- `UTPRTopUpTaxCarryForward`.
- `Employees`, optionnel.
- `TangibleAssetValue`, optionnel.
- `UTPRPercentage`.
- `UTPRTopUpTaxAttributed`.
- `AddCashTaxExpense`.
- `UTPRTopUpTaxCarriedForward`.

## Champs du formulaire

Le formulaire utilise les noms Java attendus par `FormBindingService`, tout en
gardant des libelles proches du XSD :

- `recipientJurisdictionCodes` pour `RecJurCode`.
- `attributionLines[j].jurisdictionCode` pour `ResCountryCode`.
- `allocatedTopUpTaxAmount` pour `UTPRTopUpTaxAttributed`.
- `additionalCashTaxExpense` pour `AddCashTaxExpense`.
- `additionalDataPoints` pour les informations libres exportables.

Les champs XSD `xsd:integer` sont presentes avec `type="number"` et
`step="1"`. `UTPRPercentage` et `AdditionalDataPoint.Percentage` sont saisis en
pourcentage lisible, puis convertis dans le modele en valeur interne de 0 a 1.

## Actions disponibles

- Ajouter ou supprimer un bloc `UTPRAttribution`.
- Ajouter ou supprimer une ligne `Attribution` dans un bloc.
- Ajouter ou supprimer un `AdditionalDataPoint` dans un bloc.
- Appliquer les suggestions `DocRefId` via le mecanisme `DocSpec` existant.
- Enregistrer le bloc courant dans le brouillon de session.

Les actions de liste bindent d'abord les champs deja affiches afin de conserver
les saisies avant d'ajouter ou retirer l'element demande.

## Limites de cette iteration

- Aucun export XML final n'est genere ici.
- Les XSD ne sont pas modifies.
- Les commentaires libres ne sont pas saisis au niveau d'une ligne
  `Attribution`, car le XSD ne prevoit pas d'element `Comment` a cet endroit.
- Les valeurs decimales saisies dans des champs entiers sont signalees par la
  validation applicative, mais la saisie reste conservee dans le brouillon.

## Reste a faire pour l'export XML

- Brancher l'export final de `GLOBEBody/UTPRAttribution`.
- Mapper les noms metier Java vers les elements XSD exacts lors de la
  serialisation.
- Filtrer ou traiter les lignes et `AdditionalDataPoint` vides selon la
  strategie d'export retenue.
