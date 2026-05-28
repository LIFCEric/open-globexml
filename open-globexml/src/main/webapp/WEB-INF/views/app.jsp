<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.openglobexml.model.GlobeReturn" %>
<%@ page import="fr.openglobexml.service.validation.ValidationMessage" %>
<%@ page import="fr.openglobexml.service.validation.ValidationResult" %>
<%@ page import="fr.openglobexml.service.validation.ValidationSeverity" %>
<%@ page import="fr.openglobexml.service.workflow.GlobeWorkflowStep" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%!
    private String html(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String validationClass(ValidationSeverity severity) {
        if (severity == ValidationSeverity.BLOCKING) {
            return "blocking";
        }
        if (severity == ValidationSeverity.ERROR) {
            return "error";
        }
        if (severity == ValidationSeverity.WARNING) {
            return "warning";
        }
        return "info";
    }
%>
<%
    GlobeReturn draft = (GlobeReturn) request.getAttribute("draft");
    List<GlobeWorkflowStep> workflowSteps = (List<GlobeWorkflowStep>) request.getAttribute("workflowSteps");
    if (workflowSteps == null) {
        workflowSteps = Collections.emptyList();
    }

    GlobeWorkflowStep currentStep = (GlobeWorkflowStep) request.getAttribute("currentStep");
    if (currentStep == null) {
        currentStep = GlobeWorkflowStep.WELCOME;
    }

    Object completionObject = request.getAttribute("completionPercentage");
    int completionPercentage = completionObject instanceof Number ? ((Number) completionObject).intValue() : 0;

    ValidationResult validationResult = (ValidationResult) request.getAttribute("validationResult");
    Map<GlobeWorkflowStep, Boolean> accessibleSteps =
            (Map<GlobeWorkflowStep, Boolean>) request.getAttribute("accessibleSteps");
    if (accessibleSteps == null) {
        accessibleSteps = Collections.emptyMap();
    }

    boolean canGoPrevious = Boolean.TRUE.equals(request.getAttribute("canGoPrevious"));
    boolean canGoNext = Boolean.TRUE.equals(request.getAttribute("canGoNext"));
    String contextPath = request.getContextPath();
    String appAction = contextPath + "/app";

    int summaryCount = draft != null && draft.getSummaries() != null ? draft.getSummaries().size() : 0;
    int jurisdictionCount = draft != null && draft.getJurisdictionSections() != null
            ? draft.getJurisdictionSections().size()
            : 0;
    int utprCount = draft != null && draft.getUtprAttributions() != null ? draft.getUtprAttributions().size() : 0;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Open GloBeXML - Application</title>
    <style>
        :root {
            --color-ink: #172033;
            --color-muted: #647084;
            --color-line: #d8dde8;
            --color-surface: #ffffff;
            --color-page: #f6f8fb;
            --color-primary: #2457c5;
            --color-primary-dark: #1d469f;
            --color-accent: #1f8a70;
            --color-danger: #b42318;
            --color-warning: #946200;
            --color-info: #2457c5;
            --shadow-soft: 0 14px 34px rgba(23, 32, 51, 0.07);
        }

        * {
            box-sizing: border-box;
        }

        body {
            min-height: 100vh;
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            color: var(--color-ink);
            background:
                linear-gradient(135deg, rgba(36, 87, 197, 0.08), transparent 36%),
                linear-gradient(315deg, rgba(31, 138, 112, 0.07), transparent 42%),
                var(--color-page);
        }

        button,
        input {
            font: inherit;
        }

        .page {
            width: min(1240px, calc(100% - 32px));
            margin: 0 auto;
            padding: 28px 0;
        }

        .topbar {
            display: flex;
            gap: 18px;
            align-items: flex-start;
            justify-content: space-between;
            margin-bottom: 22px;
        }

        .eyebrow {
            margin: 0 0 7px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 700;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        h1 {
            margin: 0;
            font-size: clamp(2rem, 4vw, 3.2rem);
            line-height: 1;
            letter-spacing: 0;
        }

        .subtitle {
            margin: 10px 0 0;
            color: var(--color-primary-dark);
            font-size: 1.15rem;
            font-weight: 700;
        }

        .top-actions,
        .step-actions,
        .inline-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
        }

        .button {
            display: inline-flex;
            min-height: 42px;
            align-items: center;
            justify-content: center;
            padding: 0 15px;
            border: 1px solid transparent;
            border-radius: 6px;
            cursor: pointer;
            font-size: 0.94rem;
            font-weight: 700;
            line-height: 1.2;
            text-decoration: none;
            transition: background-color 160ms ease, border-color 160ms ease, color 160ms ease;
        }

        .button:disabled {
            cursor: not-allowed;
            opacity: 0.45;
        }

        .button-primary {
            color: #ffffff;
            background: var(--color-primary);
            border-color: var(--color-primary);
        }

        .button-primary:hover,
        .button-primary:focus {
            background: var(--color-primary-dark);
            border-color: var(--color-primary-dark);
        }

        .button-secondary {
            color: var(--color-primary-dark);
            background: #ffffff;
            border-color: var(--color-line);
        }

        .button-secondary:hover,
        .button-secondary:focus {
            border-color: var(--color-primary);
        }

        .button-danger {
            color: var(--color-danger);
            background: #ffffff;
            border-color: #f1b8b3;
        }

        .layout {
            display: grid;
            grid-template-columns: 310px minmax(0, 1fr);
            gap: 22px;
            align-items: start;
        }

        .sidebar,
        .main-panel,
        .messages-panel {
            border: 1px solid rgba(216, 221, 232, 0.9);
            border-radius: 8px;
            background: rgba(255, 255, 255, 0.93);
            box-shadow: var(--shadow-soft);
        }

        .sidebar {
            padding: 18px;
            position: sticky;
            top: 20px;
        }

        .progress-header {
            display: flex;
            align-items: baseline;
            justify-content: space-between;
            gap: 14px;
            margin-bottom: 10px;
        }

        .progress-header h2,
        .main-panel h2,
        .messages-panel h2 {
            margin: 0;
            font-size: 1.02rem;
        }

        .progress-value {
            color: var(--color-primary-dark);
            font-size: 1.35rem;
            font-weight: 800;
        }

        .progress-track {
            width: 100%;
            height: 10px;
            overflow: hidden;
            border-radius: 999px;
            background: #e7ebf3;
        }

        .progress-fill {
            height: 100%;
            border-radius: inherit;
            background: var(--color-accent);
        }

        .workflow {
            display: grid;
            gap: 8px;
            margin-top: 18px;
        }

        .workflow form {
            margin: 0;
        }

        .workflow-step {
            display: grid;
            width: 100%;
            grid-template-columns: 34px minmax(0, 1fr);
            gap: 10px;
            align-items: start;
            padding: 10px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            color: var(--color-ink);
            background: #ffffff;
            cursor: pointer;
            text-align: left;
        }

        .workflow-step[disabled] {
            cursor: not-allowed;
            opacity: 0.55;
        }

        .workflow-step.current {
            border-color: var(--color-primary);
            background: #f3f7ff;
            box-shadow: inset 4px 0 0 var(--color-primary);
        }

        .step-number {
            display: inline-flex;
            width: 28px;
            height: 28px;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            color: #ffffff;
            background: var(--color-primary);
            font-size: 0.78rem;
            font-weight: 800;
        }

        .step-label {
            display: block;
            font-weight: 800;
        }

        .step-description {
            display: block;
            margin-top: 4px;
            color: var(--color-muted);
            font-size: 0.82rem;
            line-height: 1.35;
        }

        .content-stack {
            display: grid;
            gap: 18px;
        }

        .main-panel,
        .messages-panel {
            padding: 24px;
        }

        .current-step-label {
            margin: 0 0 7px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 800;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        .step-summary {
            margin: 0;
            color: var(--color-muted);
            line-height: 1.65;
        }

        .field-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 12px;
            margin: 20px 0 0;
        }

        .field-item {
            min-height: 74px;
            padding: 14px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .field-item strong {
            display: block;
            margin-bottom: 6px;
        }

        .field-item span {
            color: var(--color-muted);
            font-size: 0.92rem;
            line-height: 1.45;
        }

        .draft-stats {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 12px;
            margin-top: 20px;
        }

        .stat {
            padding: 14px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .stat-value {
            display: block;
            color: var(--color-primary-dark);
            font-size: 1.6rem;
            font-weight: 800;
        }

        .stat-label {
            color: var(--color-muted);
            font-size: 0.88rem;
        }

        .messages-list {
            display: grid;
            gap: 10px;
            margin: 16px 0 0;
            padding: 0;
            list-style: none;
        }

        .validation-message {
            padding: 12px 14px;
            border: 1px solid var(--color-line);
            border-left-width: 4px;
            border-radius: 8px;
            background: #ffffff;
        }

        .validation-message.info {
            border-left-color: var(--color-info);
        }

        .validation-message.warning {
            border-left-color: var(--color-warning);
        }

        .validation-message.error,
        .validation-message.blocking {
            border-left-color: var(--color-danger);
        }

        .message-severity {
            display: inline-block;
            margin-bottom: 4px;
            color: var(--color-muted);
            font-size: 0.76rem;
            font-weight: 800;
            letter-spacing: 0.06em;
            text-transform: uppercase;
        }

        .message-text {
            margin: 0;
            line-height: 1.5;
        }

        .message-path {
            margin-top: 4px;
            color: var(--color-muted);
            font-size: 0.84rem;
        }

        .empty-state {
            margin: 16px 0 0;
            padding: 14px;
            border: 1px solid #cfe5dc;
            border-radius: 8px;
            color: #17644f;
            background: #f2fbf7;
        }

        .step-actions {
            margin-top: 22px;
            padding-top: 18px;
            border-top: 1px solid var(--color-line);
        }

        .step-actions form,
        .top-actions form,
        .inline-actions form {
            margin: 0;
        }

        @media (max-width: 920px) {
            .topbar {
                flex-direction: column;
            }

            .layout {
                grid-template-columns: 1fr;
            }

            .sidebar {
                position: static;
            }
        }

        @media (max-width: 620px) {
            .page {
                width: min(100% - 24px, 1240px);
                padding-top: 18px;
            }

            .top-actions,
            .step-actions,
            .top-actions form,
            .step-actions form,
            .button {
                width: 100%;
            }

            .field-grid,
            .draft-stats {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
<div class="page">
    <header class="topbar">
        <div>
            <p class="eyebrow">Pilier 2 / GIR XML</p>
            <h1>Open GloBeXML</h1>
            <p class="subtitle">Espace de pr&eacute;paration de la d&eacute;claration</p>
        </div>

        <div class="top-actions" aria-label="Actions du brouillon">
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="new-draft">
                <button class="button button-primary" type="submit">Nouveau brouillon</button>
            </form>
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="reset-draft">
                <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                <button class="button button-danger" type="submit">R&eacute;initialiser</button>
            </form>
            <a class="button button-secondary" href="<%= html(contextPath) %>/">Retour accueil</a>
        </div>
    </header>

    <div class="layout">
        <aside class="sidebar" aria-label="Workflow">
            <div class="progress-header">
                <h2>Avancement</h2>
                <span class="progress-value"><%= completionPercentage %>%</span>
            </div>
            <div class="progress-track" aria-label="Pourcentage d'avancement">
                <div class="progress-fill" style="width: <%= completionPercentage %>%"></div>
            </div>

            <nav class="workflow" aria-label="Etapes du workflow">
                <% for (GlobeWorkflowStep step : workflowSteps) {
                    boolean accessible = Boolean.TRUE.equals(accessibleSteps.get(step));
                    boolean current = step == currentStep;
                    String buttonClass = "workflow-step" + (current ? " current" : "");
                %>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="go-step">
                        <input type="hidden" name="step" value="<%= html(step.getCode()) %>">
                        <button class="<%= buttonClass %>" type="submit" <%= accessible ? "" : "disabled" %>>
                            <span class="step-number"><%= step.ordinal() + 1 %></span>
                            <span>
                                <span class="step-label"><%= html(step.getLabel()) %></span>
                                <span class="step-description"><%= html(step.getDescription()) %></span>
                            </span>
                        </button>
                    </form>
                <% } %>
            </nav>
        </aside>

        <main class="content-stack">
            <section class="main-panel" aria-labelledby="current-step-title">
                <p class="current-step-label">Etape courante</p>
                <h2 id="current-step-title"><%= html(currentStep.getLabel()) %></h2>
                <p class="step-summary"><%= html(currentStep.getDescription()) %></p>

                <% if (currentStep == GlobeWorkflowStep.WELCOME) { %>
                    <div class="field-grid">
                        <div class="field-item">
                            <strong>Demarrage du parcours</strong>
                            <span>Le brouillon courant est cree automatiquement et conserve dans la session HTTP.</span>
                        </div>
                        <div class="field-item">
                            <strong>Preparation progressive</strong>
                            <span>Chaque bloc sera transforme en formulaire dedie au fil des prochaines etapes.</span>
                        </div>
                    </div>
                    <div class="inline-actions" style="margin-top: 20px;">
                        <form action="<%= html(appAction) %>" method="post">
                            <input type="hidden" name="action" value="go-step">
                            <input type="hidden" name="step" value="message-spec">
                            <button class="button button-primary" type="submit">Commencer</button>
                        </form>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Identifiant du message</strong><span>Reference GIR, type de message et indicateur de correction.</span></div>
                        <div class="field-item"><strong>Pays techniques</strong><span>Pays emetteur, pays destinataire et informations de transmission.</span></div>
                        <div class="field-item"><strong>Periode et horodatage</strong><span>Periode de reporting et horodatage du message.</span></div>
                        <div class="field-item"><strong>Automatisation prevue</strong><span>Ce bloc sera largement alimente par l'application lors des futurs exports.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.FILING_INFO) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite declarante</strong><span>Nom, TIN, pays de residence et references documentaires.</span></div>
                        <div class="field-item"><strong>Role</strong><span>Statut de l'entite dans le depot de la declaration.</span></div>
                        <div class="field-item"><strong>Groupe</strong><span>Nom du groupe MNE et informations complementaires.</span></div>
                        <div class="field-item"><strong>Periode</strong><span>Date de debut et date de fin de la periode fiscale.</span></div>
                        <div class="field-item"><strong>Norme comptable</strong><span>Referentiel et type d'etats financiers consolides.</span></div>
                        <div class="field-item"><strong>Devise</strong><span>Monnaie de presentation attendue pour les montants.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.GENERAL_SECTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite mere ultime</strong><span>Identification de l'UPE et statuts GloBE applicables.</span></div>
                        <div class="field-item"><strong>Entites constitutives</strong><span>Liste des entites du groupe et leurs liens de detention.</span></div>
                        <div class="field-item"><strong>Entites exclues</strong><span>Entites hors perimetre et motifs d'exclusion.</span></div>
                        <div class="field-item"><strong>Changements de structure</strong><span>Evenements de detention ou de structure depuis l'exercice precedent.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.SUMMARY) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Synthese par juridiction</strong><span>Donnees agregees par pays ou sous-groupe.</span></div>
                        <div class="field-item"><strong>Droits a taxer</strong><span>Juridictions disposant de droits d'imposition.</span></div>
                        <div class="field-item"><strong>Regimes de protection</strong><span>Safe harbours et exclusions applicables.</span></div>
                        <div class="field-item"><strong>Tranches d'impot complementaire</strong><span>Fourchettes QDMTT, GloBE et domestic top-up tax.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.JURISDICTION_SECTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Regimes de protection</strong><span>Choix et justification des regimes applicables.</span></div>
                        <div class="field-item"><strong>Calcul ETR</strong><span>Base de calcul du taux effectif d'imposition.</span></div>
                        <div class="field-item"><strong>Impots couverts</strong><span>Montants fiscaux retenus dans la juridiction.</span></div>
                        <div class="field-item"><strong>Impot complementaire</strong><span>Calcul et ventilation du top-up tax.</span></div>
                        <div class="field-item"><strong>Allocation</strong><span>Repartition entre entites ou mecanismes applicables.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.UTPR_ATTRIBUTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Attribution RBII / UTPR</strong><span>Parametres d'attribution de l'impot complementaire.</span></div>
                        <div class="field-item"><strong>Juridictions</strong><span>Pays concernes par l'allocation UTPR.</span></div>
                        <div class="field-item"><strong>Pourcentages</strong><span>Pourcentages UTPR retenus pour chaque juridiction.</span></div>
                        <div class="field-item"><strong>Montants alloues</strong><span>Montants entrants, attribues et reportes.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.REVIEW) { %>
                    <p class="step-summary" style="margin-top: 16px;">
                        Relecture generale du brouillon avant la preparation de l'export. Les messages de validation
                        affiches ci-dessous seront enrichis lorsque les formulaires detailles seront ajoutes.
                    </p>
                    <div class="draft-stats">
                        <div class="stat"><span class="stat-value"><%= summaryCount %></span><span class="stat-label">Syntheses</span></div>
                        <div class="stat"><span class="stat-value"><%= jurisdictionCount %></span><span class="stat-label">Sections juridiction</span></div>
                        <div class="stat"><span class="stat-value"><%= utprCount %></span><span class="stat-label">Blocs UTPR</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.EXPORT) { %>
                    <div class="field-grid">
                        <div class="field-item">
                            <strong>Export XML</strong>
                            <span>La generation du fichier XML sera disponible ulterieurement.</span>
                        </div>
                        <div class="field-item">
                            <strong>Controle prealable</strong>
                            <span>Le brouillon devra etre complet et valide avant tout export.</span>
                        </div>
                    </div>
                <% } %>

                <div class="step-actions" aria-label="Navigation">
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="previous">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-secondary" type="submit" <%= canGoPrevious ? "" : "disabled" %>>Pr&eacute;c&eacute;dent</button>
                    </form>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="next">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-primary" type="submit" <%= canGoNext ? "" : "disabled" %>>Suivant</button>
                    </form>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="validate">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-secondary" type="submit">Valider le brouillon</button>
                    </form>
                </div>
            </section>

            <section class="messages-panel" aria-labelledby="validation-title">
                <h2 id="validation-title">Messages de validation</h2>
                <% if (validationResult == null || !validationResult.hasMessages()) { %>
                    <div class="empty-state">Aucun message de validation pour le bloc courant.</div>
                <% } else { %>
                    <ul class="messages-list">
                        <% for (ValidationMessage message : validationResult.getMessages()) { %>
                            <li class="validation-message <%= validationClass(message.getSeverity()) %>">
                                <span class="message-severity"><%= html(message.getSeverity()) %></span>
                                <p class="message-text"><%= html(message.getMessage()) %></p>
                                <% if (message.getFieldPath() != null && !message.getFieldPath().isBlank()) { %>
                                    <div class="message-path"><%= html(message.getFieldPath()) %></div>
                                <% } %>
                            </li>
                        <% } %>
                    </ul>
                <% } %>
            </section>
        </main>
    </div>
</div>
</body>
</html>
