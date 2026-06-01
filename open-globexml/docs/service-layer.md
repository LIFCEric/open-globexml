# Couche service Open GloBeXML

## Role

La couche service prepare le futur workflow JSP / Servlet sans introduire de
framework MVC, de base de donnees ni de generation XML. Elle fournit un point
d'appui Java pur pour creer un brouillon de declaration, connaitre les etapes
accessibles, valider les champs principaux et preparer les donnees attendues par
les futurs ecrans.

Elle reste volontairement simple a ce stade : les controles sont applicatifs et
lisibles par l'utilisateur, pas une validation exhaustive du XSD GloBE.

## Packages crees

- `fr.openglobexml.service` : facade applicative pour les futurs servlets.
- `fr.openglobexml.service.draft` : cycle de vie du brouillon en session.
- `fr.openglobexml.service.workflow` : etapes et navigation du workflow.
- `fr.openglobexml.service.validation` : messages et controles applicatifs.
- `fr.openglobexml.service.reference` : listes de codes pour les formulaires.
- `fr.openglobexml.service.form` : modeles `Map<String, Object>` pour les JSP.
- `fr.openglobexml.service.identifier` : normalisation applicative des identifiants francais SIREN / IDSP.

## Services

| Service | Package | Responsabilite | Utilise par les futurs formulaires |
|---|---|---|---|
| `GlobeApplicationService` | `fr.openglobexml.service` | Facade simple pour creer un brouillon, resoudre une etape, valider et construire un modele de formulaire. | Oui, depuis les servlets de workflow. |
| `GlobeReturnDraftService` | `fr.openglobexml.service.draft` | Cree, normalise, reinitialise et inspecte une declaration en cours de saisie. | Oui, pour la session HTTP et les actions de brouillon. |
| `GlobeWorkflowService` | `fr.openglobexml.service.workflow` | Liste les etapes, calcule suivant/precedent, controle l'acces et estime l'avancement. | Oui, pour menus, boutons et redirections. |
| `GlobeReturnValidationService` | `fr.openglobexml.service.validation` | Controle les champs principaux, dates, codes pays/monnaie et pourcentages. | Oui, pour afficher les messages utilisateur. |
| `ReferenceDataService` | `fr.openglobexml.service.reference` | Fournit les options de saisie courantes codees en dur temporairement. | Oui, pour listes deroulantes et radios. |
| `FormModelService` | `fr.openglobexml.service.form` | Assemble les donnees communes et specifiques a chaque futur ecran JSP. | Oui, directement ou via la facade applicative. |
| `FrenchIdentifierService` | `fr.openglobexml.service.identifier` | Normalise les SIREN / IDSP, reconnait les formats francais et applique les attributs TIN `FR` / `GIR3001`. | Oui, pour le binding, les suggestions et les validations. |

## Cycle de vie d'un brouillon

1. Un servlet creera ou recuperera un `GlobeReturn` en session avec la cle
   `DraftSessionKeys.CURRENT_DRAFT`.
2. `GlobeReturnDraftService.createNewDraft()` initialise les blocs principaux :
   `MessageSpec`, `FilingInfo`, `GeneralSection`, les listes de `Summary` et
   `JurisdictionSection`, ainsi qu'un bloc `UTPRAttribution`.
3. Les ecrans modifieront le meme objet en session, bloc par bloc.
4. `ensureDraft()` pourra etre appele avant chaque affichage pour eviter les
   `NullPointerException`.
5. `resetDraft()` remettra le brouillon a un etat vide, sans donnees metier
   fictives.

## Logique de workflow

Les premieres etapes (`WELCOME`, `MESSAGE_SPEC`, `FILING_INFO`,
`GENERAL_SECTION`) sont accessibles meme si le brouillon est incomplet.

Les etapes avancees sont deverrouillees progressivement :

- `SUMMARY` demande un `FilingInfo` suffisamment renseigne et une structure
  generale contenant au moins une juridiction ou une entite identifiable.
- `JURISDICTION_SECTION` et `UTPR_ATTRIBUTION` demandent au moins une
  juridiction ou entite identifiee.
- `EXPORT` demande les blocs essentiels complets, ainsi qu'au moins une
  synthese et une section juridiction complete.

Cette logique est centralisee dans `GlobeWorkflowService` et reste facile a
adapter lorsque les vrais ecrans seront disponibles.

## Validation applicative

`GlobeReturnValidationService` controle notamment :

- les champs principaux obligatoires ;
- la coherence des dates de periode ;
- la longueur des codes pays lorsqu'ils sont renseignes ;
- la longueur des codes monnaie lorsqu'ils sont renseignes ;
- les pourcentages negatifs ;
- `MessageType`, qui doit valoir `GIR` lorsqu'il est renseigne ;
- les TIN francais : warning si un TIN d'entite francaise ne ressemble pas a un SIREN ou IDSP, si `issuedBy` n'est pas `FR`, ou si `TypeOfTIN` n'est pas `GIR3001` alors que l'identifiant ressemble a un SIREN ou IDSP ;
- le cas `TIN=NOTIN`, qui doit rester associe a `TypeOfTIN=GIR3004`, `unknown=true` et sans `issuedBy` ;
- un avertissement non bloquant lorsque les pays d'un depot France semblent
  differents de `FR`.

Les messages sont portes par `ValidationResult`, `ValidationMessage` et
`ValidationSeverity`. Les erreurs bloquantes sont reservees aux cas techniques
ou le brouillon ou un bloc attendu est absent.

## Ce qui n'est pas encore implemente

- Pas de formulaire JSP ni de servlet de workflow.
- Pas de generation XML finale.
- Pas de validation XSD complete.
- Pas de controles fiscaux DGFiP exhaustifs.
- Pas de stockage fichier.
- Pas de base de donnees.
- Pas de dependance externe ni de framework d'injection.
- Pas d'extraction automatique des listes depuis les XSD.

## Prochaines etapes recommandees

1. Creer un servlet de workflow qui lit `DraftSessionKeys.CURRENT_DRAFT` et
   `DraftSessionKeys.CURRENT_STEP`.
2. Ajouter les JSP sous `/WEB-INF/views/` en commencant par `welcome.jsp`,
   `message-spec.jsp` et `filing-info.jsp`.
3. Brancher `GlobeApplicationService.buildFormModel()` pour alimenter les JSP.
4. Ajouter les actions POST par bloc, avec normalisation via
   `GlobeReturnDraftService.ensureDraft()`.
5. Afficher `ValidationResult` dans les JSP avant d'ouvrir progressivement les
   etapes `SUMMARY`, `JURISDICTION_SECTION`, puis `REVIEW`.
6. Ajouter plus tard une validation XSD et un service d'export XML separe.
