# MessageRefId

## Role

`MessageRefId` est l'identifiant unique du message XML GIR. Il sert a distinguer un message transmis d'un autre et sera repris lors de la future generation XML.

Cette etape ne genere pas encore le XML final : elle aide seulement l'utilisateur a construire une reference conforme au format attendu pour un depot France.

## Format France

Pour un depot en France, le format attendu est :

```text
FR + YYYY + FR + SIREN/IDSP + DyyyyMMddHHmmss
```

Exemple :

```text
FR2024FR123456789D20260529143015
```

| Segment | Source | Exemple |
|---|---|---|
| FR | Constante pays emetteur | FR |
| YYYY | Annee de ReportingPeriod | 2024 |
| FR | Constante pays destinataire | FR |
| SIREN / IDSP | Champ applicatif declarant, mappe vers `FilingCE/TIN` | 123456789 |
| DyyyyMMddHHmmss | Suffixe unique genere | D20260529143015 |

## Origine des donnees

- Annee : `MessageSpec.reportingPeriod`
- SIREN / IDSP declarant : champ applicatif `FilingInfo.filingEntity.sirenOrIdsp`, stocke dans `FilingInfo.filingEntity.tin`
- Suffixe : genere automatiquement avec le format `DyyyyMMddHHmmss`

Le SIREN / IDSP est nettoye avant suggestion par `FrenchIdentifierService` : suppression des espaces, espaces insecables, tirets de presentation et separateurs usuels, conservation des caracteres alphanumeriques utiles et conversion en majuscules.

Ce champ n'est pas une balise XML autonome. Dans l'export GIR, il reste represente par `FilingCE/TIN`, avec `issuedBy="FR"` et `TypeOfTIN="GIR3001"` lorsqu'il s'agit d'un SIREN ou IDSP francais.

## Bouton de suggestion

Le bouton `Utiliser la reference suggeree` declenche un POST explicite :

```text
POST /app
action=apply-message-ref-suggestion
step=message-spec
```

Cette action peut ecraser la valeur existante uniquement parce que l'utilisateur a clique explicitement sur le bouton. Si `ReportingPeriod` ou le SIREN / IDSP manque, la valeur existante est conservee et un message flash explique les donnees a renseigner.

## Validations applicatives

La validation reste pedagogique et ajoute des warnings si `MessageRefId` :

- depasse 170 caracteres ;
- contient un espace ;
- contient `_` ;
- contient `-` ;
- contient un caractere non alphanumerique ;
- ne commence pas par `FR` pour un depot France ;
- ne commence pas par `FRYYYYFR` quand l'annee de `ReportingPeriod` est disponible pour un depot France.

Le binding aide l'utilisateur en supprimant les espaces simples et espaces insecables, puis en convertissant la valeur en majuscules. Les tirets et underscores ne sont pas supprimes automatiquement pour que la validation puisse les signaler.

## Limites actuelles

- L'unicite finale n'est pas encore verifiee contre un historique de depots.
- Le suffixe est horodate mais reste une convention applicative de brouillon.
- Aucun XML n'est genere a cette etape.
- Le SIREN / IDSP est controle uniquement au format. Aucun controle administratif d'existence DGFiP n'est effectue.
