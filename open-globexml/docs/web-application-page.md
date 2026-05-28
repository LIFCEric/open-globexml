# Page applicative Open GloBeXML

## Role general

La page applicative introduit le premier espace de travail Servlet + JSP du
projet. Elle permet de creer ou reprendre un brouillon de declaration GloBE,
de naviguer dans le workflow, d'afficher l'avancement et de consulter les
messages de validation, sans encore saisir tous les champs metier ni generer
de fichier XML.

| Element | Type | Role |
|---|---|---|
| ApplicationController | Servlet | Controleur principal |
| DraftSessionManager | Utilitaire | Gestion du brouillon en session |
| WebNavigationUtils | Utilitaire | Construction des URLs applicatives |
| RequestParamUtils | Utilitaire | Lecture securisee des parametres |
| app.jsp | JSP | Page applicative principale |

## ApplicationController

`ApplicationController` est mappe sur `/app` avec `@WebServlet("/app")`. Il
constitue le point d'entree de l'espace applicatif et garde une responsabilite
HTTP simple :

- recuperer ou creer le `GlobeReturn` courant ;
- resoudre l'etape demandee par le parametre `step` ;
- verifier que cette etape est accessible ;
- construire le modele de page via `GlobeApplicationService` ;
- exposer les attributs attendus par la JSP ;
- forwarder vers `/WEB-INF/views/app.jsp`.

La logique metier reste dans les services existants : `GlobeReturnDraftService`,
`GlobeWorkflowService`, `GlobeReturnValidationService` et `FormModelService`
via la facade `GlobeApplicationService`.

## Cycle GET / POST

### GET

Un appel `GET /app` ou `GET /app?step=filing-info` :

1. recupere le brouillon depuis la session HTTP ;
2. cree automatiquement un brouillon vide si la session est neuve ;
3. resout le code d'etape avec le service applicatif ;
4. revient a la premiere etape accessible si le code est inconnu ou verrouille ;
5. construit le modele de page ;
6. transmet la requete a la JSP unique.

### POST

Les actions POST modifient l'etat applicatif minimal puis redirigent vers
`/app?step=...` afin d'eviter la resoumission de formulaire.

Actions prises en charge :

- `new-draft` : cree un nouveau brouillon et revient a `WELCOME` ;
- `reset-draft` : vide le brouillon courant et revient a `WELCOME` ;
- `go-step` : tente d'ouvrir l'etape demandee ;
- `validate` : relance la validation globale et reste sur l'etape courante ;
- `next` : ouvre l'etape suivante si elle est accessible ;
- `previous` : revient a l'etape precedente.

## Gestion du brouillon en session

`DraftSessionManager` centralise les acces aux attributs de session :

- `currentGlobeReturnDraft` pour le brouillon `GlobeReturn` ;
- `currentGlobeWorkflowStep` pour l'etape courante.

Il reutilise `DraftSessionKeys` lorsque ces constantes sont disponibles. Le
controleur appelle `getOrCreateDraft()` avant chaque affichage ou action, ce
qui evite les erreurs lorsque la session est vide ou expiree.

## Navigation dans le workflow

`GlobeWorkflowService` fournit la liste des etapes, les etapes precedente et
suivante, l'accessibilite et le pourcentage d'avancement. Les premieres etapes
restent accessibles pour permettre la preparation initiale. Les etapes avancees
sont deverrouillees selon l'etat du brouillon.

Si un utilisateur demande une etape inconnue ou non accessible, le controleur
revient a la premiere etape accessible, en pratique `WELCOME` pour un brouillon
vide.

## Attributs transmis a la JSP

La JSP recoit les attributs principaux suivants :

- `draft` : brouillon `GlobeReturn` courant ;
- `workflowSteps` : liste ordonnee des etapes ;
- `currentStep` : etape affichee ;
- `completionPercentage` : avancement calcule ;
- `validationResult` : messages de validation du bloc ou du brouillon ;
- `accessibleSteps` : accessibilite des etapes pour la barre de workflow ;
- `previousStep`, `nextStep`, `canGoPrevious`, `canGoNext` : aide a la navigation ;
- attributs specifiques produits par `FormModelService`, par exemple
  `messageSpec`, `filingInfo`, `generalSection`, `summaries`,
  `jurisdictionSections` ou `utprAttributions` selon l'etape.

## Limites actuelles

Cette etape ne cree pas encore les formulaires detailles. La page est une page
de pilotage et d'orientation :

- aucun champ metier n'est persiste depuis la JSP ;
- aucune base de donnees n'est introduite ;
- aucune dependance externe n'est ajoutee ;
- aucun XML n'est genere ;
- les messages de validation refletent l'etat encore vide ou partiellement
  renseigne du brouillon en session.

## Prochaines etapes

Les prochains travaux peuvent transformer progressivement chaque bloc en
formulaire detaille :

1. ajouter les formulaires `MessageSpec` et `FilingInfo` ;
2. gerer les listes dynamiques d'entites dans `GeneralSection` ;
3. ajouter les ecrans de synthese et de juridiction ;
4. permettre l'ajout de lignes UTPR ;
5. conserver les donnees saisies dans le brouillon de session ;
6. brancher ensuite la validation XSD puis l'export XML.
