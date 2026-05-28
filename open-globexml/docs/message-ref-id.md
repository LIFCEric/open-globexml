# MessageRefId

## Role

`MessageRefId` est l'identifiant unique du message XML GIR. Il sert a distinguer un message transmis d'un autre et sera repris lors de la future generation XML.

Cette etape ne genere pas encore le XML final : elle aide seulement l'utilisateur a construire une reference conforme au format attendu pour un depot France.

## Format France

Pour un depot en France, le format attendu est :

```text
FRYYYYFRSIRENX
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
| SIREN | TIN de l'entite declarante | 123456789 |
| X | Suffixe unique genere | D20260529143015 |

## Origine des donnees

- Annee : `MessageSpec.reportingPeriod`
- SIREN : `FilingInfo.filingEntity.tin`
- Suffixe : genere automatiquement avec le format `DyyyyMMddHHmmss`

Le SIREN est nettoye avant suggestion : trim, suppression des espaces, conservation des seuls caracteres alphanumeriques et conversion en majuscules.

## Bouton de suggestion

Le bouton `Utiliser la reference suggeree` declenche un POST explicite :

```text
POST /app
action=apply-message-ref-suggestion
step=message-spec
```

Cette action peut ecraser la valeur existante uniquement parce que l'utilisateur a clique explicitement sur le bouton. Si `ReportingPeriod` ou le SIREN manque, la valeur existante est conservee et un message flash explique les donnees a renseigner.

## Validations applicatives

La validation reste pedagogique et ajoute des warnings si `MessageRefId` :

- depasse 200 caracteres ;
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
- Le TIN est utilise comme source du SIREN sans controle administratif complet.
