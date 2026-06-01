# Formulaire FilingInfo

## Role du bloc

`FilingInfo` porte les informations metier principales de la declaration GIR : entite declarante, groupe MNE, periode fiscale, informations comptables et references documentaires du bloc.

Dans Open GloBeXML, cette etape prepare le brouillon applicatif. Elle ne genere pas le XML final.

## Correspondance 2259-SD

Le formulaire aide a renseigner les informations attendues pour preparer une declaration GloBE Information Return / formulaire 2259-SD : identification de l'entite qui depose, role dans la declaration, exercice couvert, devise de presentation et reference technique du bloc `FilingInfo`.

## Champs editables

Le formulaire `/app?step=filing-info` edite :

- `FilingCE.Name`
- champ applicatif `SIREN / IDSP declarant`, mappe vers `FilingCE.TIN`
- `TIN issuedBy`
- `TypeOfTIN`
- `ResCountryCode`
- `Role`
- `NameMNE`
- `AdditionalInfo`
- `Period.Start`
- `Period.End`
- `AccountingInfo.CFSofUPE`
- `AccountingInfo.FAS`
- `AccountingInfo.Currency`
- `DocSpec.DocTypeIndic`
- `DocSpec.DocRefId`
- `DocSpec.CorrDocRefId`

## Valeurs par defaut France

Quand l'utilisateur arrive sur l'etape `FILING_INFO`, l'application cree les sous-objets manquants et applique les valeurs France uniquement si les champs sont vides :

- `FilingCE.ResCountryCode = FR`
- `TIN issuedBy = FR`
- `TypeOfTIN = GIR3001`
- `AccountingInfo.Currency = EUR`
- `DocSpec.DocTypeIndic = OECD1`

Le bouton `Appliquer les valeurs France` declenche explicitement la meme logique sans ecraser les valeurs deja renseignees.

## Logique SIREN / IDSP et TIN XML

Le formulaire affiche un champ metier `SIREN / IDSP declarant` pour faciliter la saisie francaise. Ce champ n'est pas une balise XML autonome : il reste techniquement synchronise avec `FilingCE/TIN`.

Pour une entite francaise disposant d'un SIREN ou d'un IDSP :

- `FilingCE/TIN` doit contenir le SIREN ou l'IDSP normalise ;
- `TIN issuedBy` doit valoir `FR` ;
- `TypeOfTIN` doit valoir `GIR3001`.

Au binding, `FrenchIdentifierService` normalise l'identifiant : suppression des espaces, espaces insecables, tirets de presentation et separateurs usuels, conservation des caracteres alphanumeriques utiles et conversion en majuscules. Quand le champ `SIREN / IDSP declarant` est renseigne, l'application alimente automatiquement :

- `FilingCE.TIN.value` ;
- `FilingCE.TIN.issuedBy = FR` ;
- `FilingCE.TIN.TypeOfTIN = GIR3001`.

## Informations comptables

`AccountingInfo.CFSofUPE` est une enumeration obligatoire. Le formulaire propose les valeurs `GIR501`, `GIR502`, `GIR503` et `GIR504`, correspondant aux cas a, b, c et d de la definition des etats financiers consolides de l'UPE.

`AccountingInfo.FAS` reste un texte libre obligatoire, limite a 200 caracteres. Il peut contenir un referentiel comptable tel que IFRS, US GAAP, French GAAP, Local GAAP ou un autre referentiel autorise.

## Logique DocRefId

La suggestion `DocRefId` est construite au format France :

```text
FR + YYYY + SIREN_OU_IDSP + suffixe
```

`YYYY` vient de `MessageSpec.reportingPeriod` si disponible, sinon de `FilingInfo.period.endDate`. Le SIREN / IDSP vient du champ applicatif declarant, stocke dans `FilingInfo.filingEntity.tin`, puis normalise. Le suffixe est genere au format `FILyyyyMMddHHmmss`.

Exemple :

```text
FR2024123456789FIL20260529153022
```

La suggestion reste limitee a 200 caracteres. Elle n'est appliquee que sur action POST explicite.

## Actions POST

Enregistrement du bloc :

```text
POST /app
action=save-step
step=filing-info
```

Application des valeurs France :

```text
POST /app
action=apply-filing-france-defaults
step=filing-info
```

Application de la suggestion `DocRefId` :

```text
POST /app
action=apply-filing-doc-ref-suggestion
step=filing-info
```

Si la suggestion `DocRefId` est impossible, la valeur existante est conservee et un message flash demande de renseigner la periode et le SIREN / IDSP.

## Validations applicatives

| Section | Champ | Obligatoire | Aide utilisateur | Validation |
|---|---|---:|---|---|
| Entite declarante | Nom de l'entite declarante | Oui | Denomination de l'entite declarante. | Erreur si vide. |
| Entite declarante | SIREN / IDSP declarant | Oui | Champ applicatif mappe vers `FilingCE/TIN`; ne cree aucune balise XML `SIREN`. | Erreur si vide ; warning France si la forme ne ressemble pas a un SIREN ou IDSP. |
| Entite declarante | TIN issuedBy | Recommande | Pour une entite francaise, valeur attendue : FR. | Warning si absent ; warning si entite FR et valeur differente de FR. |
| Entite declarante | TypeOfTIN | Recommande | Pour un SIREN ou IDSP francais, valeur attendue : GIR3001. | Warning si absent ; warning si entite FR et valeur differente de GIR3001. |
| Entite declarante | Pays de residence | Oui | Pour une entite declarante francaise, valeur attendue : FR. | Erreur si vide ; 2 caracteres si renseigne. |
| Entite declarante | Role | Oui | Role de l'entite dans la declaration GIR. | Erreur si vide. |
| Groupe | Nom du groupe MNE | Oui | Nom du groupe d'entreprises multinationales ou du groupe national d'envergure. | Erreur si vide. |
| Groupe | AdditionalInfo | Non | Informations complementaires utiles. | Trim uniquement. |
| Periode fiscale | Date de debut | Oui | Exercice fiscal couvert par la declaration. | Erreur si vide ; doit etre avant ou egale a la date de fin. |
| Periode fiscale | Date de fin | Oui | Exercice fiscal couvert par la declaration. | Erreur si vide ; warnings si periode tres courte ou tres longue. |
| Informations comptables | Type d'etats financiers consolides | Oui | Selectionner le cas applicable de la definition des etats financiers consolides de l'UPE au sens de l'article 10.1 des regles GloBE. | Erreur si vide ; erreur si la valeur n'est pas GIR501, GIR502, GIR503 ou GIR504. |
| Informations comptables | Norme comptable | Oui | Indiquer le referentiel comptable utilise pour les etats financiers consolides de l'UPE, par exemple IFRS, US GAAP, French GAAP, Local GAAP ou un autre referentiel autorise. | Erreur si vide ; erreur au-dela de 200 caracteres. |
| Informations comptables | Devise | Oui | Devise de presentation des montants. | Erreur si vide ; 3 caracteres si renseigne. |
| References documentaires | DocTypeIndic | Oui | OECD1 correspond aux nouvelles donnees. | Erreur si vide. |
| References documentaires | DocRefId | Oui | Identifiant unique du bloc FilingInfo. Pour la France : FRYYYYSIRENX. | Erreur si vide ; warnings si espaces, tirets, underscores, caracteres non alphanumeriques, plus de 200 caracteres ou prefixe France incoherent. |
| References documentaires | CorrDocRefId | Non | A renseigner pour correction ou suppression. | Normalisation identifiant. |

## Limites actuelles

- La validation reste pedagogique et ne remplace pas le controle XSD ou DGFiP complet.
- L'unicite finale de `DocRefId` n'est pas encore verifiee contre un historique de depots.
- La synchronisation entre `FilingInfo.period.endDate` et `MessageSpec.reportingPeriod` est seulement rappelee dans l'interface.
- Aucun XML n'est genere a cette etape.
- Aucun stockage base de donnees n'est ajoute ; le brouillon reste en session.
- Aucun controle administratif d'existence DGFiP n'est effectue sur le SIREN ou l'IDSP.

## Prochaine etape recommandee

Stabiliser la synchronisation guidee entre `FilingInfo.period.endDate` et `MessageSpec.reportingPeriod`, puis enrichir le bloc `GeneralSection` avec le meme niveau de formulaire metier.
