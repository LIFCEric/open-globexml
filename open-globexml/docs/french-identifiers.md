# Identifiants francais SIREN / IDSP

## Principe

Open GloBeXML ajoute une aide de saisie applicative `SIREN / IDSP` pour les entites francaises. Cette aide ne modifie pas le schema XML OCDE et ne cree aucune balise XML `SIREN`.

Le mapping reste le suivant :

| Champ affiche | XML genere | Attributs attendus |
|---|---|---|
| `SIREN / IDSP declarant` | `FilingCE/TIN` | `issuedBy="FR"`, `TypeOfTIN="GIR3001"` |
| `SIREN / IDSP` d'une entite francaise | `TIN` de la zone concernee | `issuedBy="FR"`, `TypeOfTIN="GIR3001"` |

## Normalisation

`FrenchIdentifierService` centralise les regles :

- suppression des espaces, espaces insecables, tirets de presentation et separateurs usuels ;
- conversion des lettres en majuscules, notamment pour les IDSP ;
- conservation des caracteres alphanumeriques utiles ;
- acceptation d'un SIREN de 9 chiffres ;
- acceptation d'un IDSP selon la logique applicative existante `IDSP` suivi de caracteres alphanumeriques.

Exemples :

| Saisie | Valeur normalisee |
|---|---|
| `123 456 789` | `123456789` |
| `123-456 789` | `123456789` |
| `idsp-ab 12` | `IDSPAB12` |

## References francaises

Les suggestions utilisent l'identifiant declarant normalise :

- `MessageRefId` : `FRYYYYFRSIRENX`
- `DocRefId` : `FRYYYYSIRENX`
- `CorrDocRefId` attendu en correction : `FRYYYYSIRENX`

Pour le declarant, la source applicative claire est le champ `SIREN / IDSP declarant`, synchronise avec `FilingInfo.filingEntity.tin`.

## NOTIN

Le cas `TIN=NOTIN` reste distinct d'un SIREN ou IDSP :

- `TIN.value = NOTIN`
- `TypeOfTIN = GIR3004`
- `unknown = true`
- `issuedBy` non renseigne

Les cas exceptionnels `GIR3002`, `GIR3003` ou `NOTIN` ne sont pas bloques par la validation pedagogique.

## Limites

La validation verifie uniquement le format. Elle ne fait aucun controle administratif d'existence DGFiP et ne remplace pas la validation XSD ni les controles metier finaux de depot.
