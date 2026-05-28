package fr.openglobexml.service.workflow;

/**
 * Etape du futur workflow de saisie d'une declaration GloBE.
 */
public enum GlobeWorkflowStep {

    WELCOME(
            "welcome",
            "Accueil",
            "Demarrage ou reprise d'un brouillon de declaration.",
            "/WEB-INF/views/welcome.jsp"),
    MESSAGE_SPEC(
            "message-spec",
            "Message",
            "Informations techniques du message GIR.",
            "/WEB-INF/views/message-spec.jsp"),
    FILING_INFO(
            "filing-info",
            "Declarant et groupe",
            "Identification du declarant, du groupe et de la periode.",
            "/WEB-INF/views/filing-info.jsp"),
    GENERAL_SECTION(
            "general-section",
            "Structure du groupe",
            "Entites, juridictions destinataires et structure generale du groupe.",
            "/WEB-INF/views/general-section.jsp"),
    SUMMARY(
            "summary",
            "Synthese",
            "Synthese par juridiction ou sous-groupe.",
            "/WEB-INF/views/summary.jsp"),
    JURISDICTION_SECTION(
            "jurisdiction-section",
            "Juridictions",
            "Donnees detaillees par juridiction.",
            "/WEB-INF/views/jurisdiction-section.jsp"),
    UTPR_ATTRIBUTION(
            "utpr-attribution",
            "Attribution UTPR",
            "Attribution de l'impot complementaire UTPR.",
            "/WEB-INF/views/utpr-attribution.jsp"),
    REVIEW(
            "review",
            "Relecture",
            "Controle applicatif avant preparation de l'export.",
            "/WEB-INF/views/review.jsp"),
    EXPORT(
            "export",
            "Export",
            "Preparation du futur export XML.",
            "/WEB-INF/views/export.jsp");

    private final String code;
    private final String label;
    private final String description;
    private final String jspPath;

    GlobeWorkflowStep(String code, String label, String description, String jspPath) {
        this.code = code;
        this.label = label;
        this.description = description;
        this.jspPath = jspPath;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getJspPath() {
        return jspPath;
    }
}
