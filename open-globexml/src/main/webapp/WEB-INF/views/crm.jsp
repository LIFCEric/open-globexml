<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.openglobexml.model.crm.CrmAnomaly" %>
<%@ page import="fr.openglobexml.model.crm.CrmAnomalyDetails" %>
<%@ page import="fr.openglobexml.model.crm.CrmDepositIdentification" %>
<%@ page import="fr.openglobexml.model.crm.CrmGir" %>
<%@ page import="fr.openglobexml.model.crm.CrmInfo" %>
<%@ page import="fr.openglobexml.service.crm.CrmAnomalyCatalog" %>
<%@ page import="fr.openglobexml.service.crm.CrmAnomalySeverity" %>
<%@ page import="fr.openglobexml.service.crm.CrmImportResult" %>
<%@ include file="/WEB-INF/jspf/layout/page-context.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/head.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/header.jspf" %>
<%@ include file="/WEB-INF/jspf/components/alert.jspf" %>
<%!
    private String crmStatusLabel(CrmGir crm) {
        if (crm == null) {
            return "Statut inconnu";
        }
        if (crm.isAccepted() && crm.hasAnomalies()) {
            return "Accept\u00E9 avec r\u00E9serves / alertes";
        }
        if (crm.isAccepted()) {
            return "Accept\u00E9 sans r\u00E9serve";
        }
        if (crm.isRejected()) {
            return "Rejet\u00E9";
        }
        return "Statut inconnu";
    }

    private String crmStatusBadgeClass(CrmGir crm) {
        if (crm != null && crm.isAccepted()) {
            return "ok";
        }
        if (crm != null && crm.isRejected()) {
            return "error";
        }
        return "muted";
    }

    private String dateDisplay(LocalDate value) {
        return value != null ? value.toString() : "Non renseigne";
    }

    private String dateTimeDisplay(LocalDateTime value) {
        return value != null ? value.toString().replace('T', ' ') : "Non renseigne";
    }
%>
<%
    CrmImportResult crmImportResult = (CrmImportResult) request.getAttribute("crmImportResult");
    CrmGir crm = crmImportResult != null ? crmImportResult.getCrm() : null;
    CrmInfo crmInfo = crm != null ? crm.getInformation() : null;
    CrmDepositIdentification depositIdentification =
            crm != null ? crm.getDepositIdentification() : null;
    CrmAnomalyDetails anomalyDetails =
            crm != null && crm.getDepositQuality() != null ? crm.getDepositQuality().getAnomalyDetails() : null;
    List<CrmAnomaly> anomalies =
            anomalyDetails != null && anomalyDetails.getAnomalies() != null
                    ? anomalyDetails.getAnomalies()
                    : Collections.emptyList();
    CrmAnomalyCatalog anomalyCatalog = request.getAttribute("crmAnomalyCatalog") instanceof CrmAnomalyCatalog
            ? (CrmAnomalyCatalog) request.getAttribute("crmAnomalyCatalog")
            : new CrmAnomalyCatalog();
%>

<div class="layout">
    <%@ include file="/WEB-INF/jspf/layout/sidebar.jspf" %>

    <main style="display:grid;gap:18px;">
        <section class="panel">
            <h2>Compte-rendu de d&eacute;p&ocirc;t CRM</h2>
            <p class="muted">
                Importez un fichier CRM XML r&eacute;cup&eacute;r&eacute; depuis l&rsquo;espace professionnel DGFiP afin de visualiser le statut du d&eacute;p&ocirc;t et les anomalies &eacute;ventuelles.
            </p>

            <form class="block-form" action="<%= request.getContextPath() %>/app/crm" method="post" enctype="multipart/form-data">
                <div class="field-grid">
                    <div class="field">
                        <label for="crmFile">Fichier CRM XML <span class="required">*</span></label>
                        <input id="crmFile" name="crmFile" type="file" accept=".xml,application/xml,text/xml" required>
                        <span class="field-help">Fichier XML CRM uniquement, limite de 5 Mo.</span>
                    </div>
                    <div class="field" style="align-self:end;">
                        <button class="button button-primary" type="submit">Visualiser le CRM</button>
                    </div>
                </div>
            </form>
        </section>

        <% if (crmImportResult != null && crmImportResult.getMessages() != null
                && !crmImportResult.getMessages().isEmpty()) { %>
            <section class="messages-panel">
                <h2><%= crmImportResult.isSuccess() ? "Messages d'import" : "Import CRM refus&eacute;" %></h2>
                <ul class="messages-list">
                    <% for (String message : crmImportResult.getMessages()) { %>
                        <li class="validation-message <%= crmImportResult.isSuccess() ? "info" : "error" %>">
                            <div class="message-text"><%= html(message) %></div>
                        </li>
                    <% } %>
                </ul>
            </section>
        <% } %>

        <% if (crm != null) { %>
            <section class="panel">
                <h2>Synth&egrave;se</h2>
                <div class="stats">
                    <div class="field-item">
                        <label>Statut du d&eacute;p&ocirc;t</label><br>
                        <span class="badge <%= crmStatusBadgeClass(crm) %>"><%= html(crmStatusLabel(crm)) %></span>
                    </div>
                    <div class="field-item">
                        <label>Nombre d'anomalies</label>
                        <div><%= crm.getEffectiveAnomalyCount() %></div>
                    </div>
                    <div class="field-item">
                        <label>Nom du CRM</label>
                        <div><%= html(displayValue(crmInfo != null ? crmInfo.getCrmName() : crmImportResult.getOriginalFileName())) %></div>
                    </div>
                    <div class="field-item">
                        <label>Date du CRM</label>
                        <div><%= html(dateTimeDisplay(crmInfo != null ? crmInfo.getCrmDate() : null)) %></div>
                    </div>
                </div>
            </section>

            <section class="panel">
                <h2>Identification du d&eacute;p&ocirc;t</h2>
                <div class="field-grid">
                    <div class="field-item">
                        <label>SIREN d&eacute;clarant</label>
                        <div><%= html(displayValue(depositIdentification != null ? depositIdentification.getDeclarantSiren() : null)) %></div>
                    </div>
                    <div class="field-item">
                        <label>Fichier d&eacute;pos&eacute; initial</label>
                        <div><%= html(displayValue(depositIdentification != null ? depositIdentification.getOriginalSubmittedFileName() : null)) %></div>
                    </div>
                    <div class="field-item">
                        <label>Exercice d&eacute;clar&eacute;</label>
                        <div>
                            <%= html(dateDisplay(depositIdentification != null ? depositIdentification.getFiscalYearStartDate() : null)) %>
                            &agrave;
                            <%= html(dateDisplay(depositIdentification != null ? depositIdentification.getFiscalYearEndDate() : null)) %>
                        </div>
                    </div>
                    <div class="field-item">
                        <label>MessageRefID</label>
                        <div><code><%= html(displayValue(depositIdentification != null ? depositIdentification.getMessageRefId() : null)) %></code></div>
                    </div>
                </div>
            </section>

            <section class="panel">
                <h2>Anomalies</h2>
                <% if (anomalies.isEmpty()) { %>
                    <div class="empty">Aucune anomalie d&eacute;taill&eacute;e dans le CRM import&eacute;.</div>
                <% } else { %>
                    <div class="data-table-wrapper">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>DocRefID</th>
                                    <th>Code anomalie</th>
                                    <th>Descriptif</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% for (CrmAnomaly anomaly : anomalies) {
                                    CrmAnomalySeverity severity = anomalyCatalog.severityOf(anomaly.getCode());
                                %>
                                    <tr>
                                        <td><code><%= html(displayValue(anomaly.getDocRefId())) %></code></td>
                                        <td>
                                            <code><%= html(displayValue(anomaly.getCode())) %></code>
                                            <% if (severity == CrmAnomalySeverity.INFORMATIVE) { %>
                                                <span class="badge muted">Information</span>
                                            <% } else if (severity == CrmAnomalySeverity.BLOCKING) { %>
                                                <span class="badge error">Bloquant</span>
                                            <% } %>
                                        </td>
                                        <td><%= html(displayValue(anomaly.getDescription())) %></td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            </section>
        <% } %>
    </main>
<%@ include file="/WEB-INF/jspf/layout/footer.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/scripts.jspf" %>
