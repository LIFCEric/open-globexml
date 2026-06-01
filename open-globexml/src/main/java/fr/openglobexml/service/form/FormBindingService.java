package fr.openglobexml.service.form;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdjustedCoveredTaxDifference;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DeMinimisSimplifiedNmceCalculation;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.Etr;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.EtrComputation;
import fr.openglobexml.model.EtrElection;
import fr.openglobexml.model.EtrException;
import fr.openglobexml.model.EtrStatus;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.IirAllocation;
import fr.openglobexml.model.InitialInternationalActivity;
import fr.openglobexml.model.InitialInternationalActivityJurisdiction;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.JurisdictionSubgroup;
import fr.openglobexml.model.JurisdictionTaxingRight;
import fr.openglobexml.model.LowTaxConstituentEntity;
import fr.openglobexml.model.LowTaxJurisdiction;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.OwnershipChange;
import fr.openglobexml.model.ParentEntityAllocation;
import fr.openglobexml.model.PreOwnership;
import fr.openglobexml.model.Qiir;
import fr.openglobexml.model.QiirException;
import fr.openglobexml.model.Qutpr;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.ReportDifference;
import fr.openglobexml.model.SafeHarbourAndExclusion;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.SummaryTaxingRight;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.TopUpTaxComputation;
import fr.openglobexml.model.TransitionalCbcrSafeHarbour;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.model.UtprJurisdiction;
import fr.openglobexml.model.UtprSafeHarbour;
import fr.openglobexml.service.identifier.FrenchIdentifierService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Lit les parametres HTTP et met a jour le brouillon conserve en session.
 */
public class FormBindingService {

    private final FrenchIdentifierService frenchIdentifierService;

    public FormBindingService() {
        this(new FrenchIdentifierService());
    }

    public FormBindingService(FrenchIdentifierService frenchIdentifierService) {
        this.frenchIdentifierService = frenchIdentifierService;
    }

    public BindingResult bindStep(HttpServletRequest request, GlobeReturn draft, GlobeWorkflowStep step) {
        if (draft == null) {
            BindingResult result = new BindingResult();
            result.addMessage("WARNING - Aucun brouillon n'est disponible pour enregistrer les donnees.");
            return result;
        }
        if (step == null) {
            BindingResult result = new BindingResult();
            result.addMessage("WARNING - Aucune etape courante n'a ete identifiee.");
            return result;
        }

        return switch (step) {
            case MESSAGE_SPEC -> bindMessageSpec(request, draft);
            case FILING_INFO -> bindFilingInfo(request, draft);
            case GENERAL_SECTION -> bindGeneralSection(request, draft);
            case SUMMARY -> bindSummary(request, draft);
            case JURISDICTION_SECTION -> bindJurisdictionSection(request, draft);
            case UTPR_ATTRIBUTION -> bindUtprAttribution(request, draft);
            default -> bindNonEditableStep(step);
        };
    }

    public BindingResult bindMessageSpec(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        MessageSpec messageSpec = ensureMessageSpec(draft);
        if (messageSpec == null) {
            result.addMessage("WARNING - Le bloc MessageSpec n'a pas pu etre cree.");
            return result;
        }

        bindString(request, result, messageSpec::setSendingEntityIn,
                "messageSpec.sendingEntityIn", "sendingEntityIn");
        bindString(request, result, messageSpec::setTransmittingCountry, FormValueParser::cleanCode,
                "messageSpec.transmittingCountry", "transmittingCountry");
        bindString(request, result, messageSpec::setReceivingCountry, FormValueParser::cleanCode,
                "messageSpec.receivingCountry", "receivingCountry");
        bindString(request, result, messageSpec::setMessageType, FormValueParser::cleanUpper,
                "messageSpec.messageType", "messageType");
        // Les tirets et underscores restent visibles pour que la validation pedagogique les signale.
        bindString(request, result, messageSpec::setMessageRefId, FormValueParser::cleanIdentifier,
                "messageSpec.messageRefId", "messageRefId");
        bindString(request, result, messageSpec::setMessageTypeIndic, FormValueParser::cleanCode,
                "messageSpec.messageTypeIndic", "messageTypeIndic");
        bindLocalDate(request, result, messageSpec::setReportingPeriod,
                "messageSpec.reportingPeriod", "reportingPeriod");
        bindLocalDateTime(request, result, messageSpec::setTimestamp,
                "messageSpec.timestamp", "timestamp");
        bindString(request, result, messageSpec::setContact, FormValueParser::clean,
                "messageSpec.contact", "contact");
        bindString(request, result, messageSpec::setWarning, FormValueParser::clean,
                "messageSpec.warning", "warning");

        return result;
    }

    public BindingResult bindFilingInfo(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        FilingInfo filingInfo = ensureFilingInfo(draft);
        if (filingInfo == null) {
            result.addMessage("WARNING - Le bloc FilingInfo n'a pas pu etre cree.");
            return result;
        }

        FilingEntity filingEntity = ensureFilingEntity(filingInfo);
        AccountingInfo accountingInfo = ensureAccountingInfo(filingInfo);
        ReportingPeriod period = ensureReportingPeriod(filingInfo);
        bindIntoDocSpec(request, result, ensureFilingDocSpec(filingInfo), "filingInfo.docSpec",
                "docTypeIndic", "docRefId", "corrDocRefId");

        bindString(request, result, filingEntity::setName, FormValueParser::clean,
                "filingInfo.filingEntity.name", "filingEntityName");
        bindString(request, result, filingInfo::setFilingEntitySirenOrIdsp,
                frenchIdentifierService::normalizeSirenOrIdsp,
                "filingInfo.filingEntity.sirenOrIdsp",
                "filingInfo.filingEntity.tin",
                "filingEntityTin");
        bindStringWithFreeValue(request, result, filingEntity::setTinIssuedBy, FormValueParser::cleanCode,
                "filingInfo.filingEntity.tinIssuedBy", "filingInfo.filingEntity.tinIssuedByFree",
                "filingEntityTinIssuedBy");
        bindString(request, result, filingEntity::setTinType, FormValueParser::cleanCode,
                "filingInfo.filingEntity.tinType", "filingEntityTinType");
        if (hasParameter(request, "filingInfo.filingEntity.sirenOrIdsp",
                "filingInfo.filingEntity.tin", "filingEntityTin")
                && FormValueParser.hasText(filingEntity.getTin())) {
            frenchIdentifierService.applyFrenchTinDefaults(filingEntity.getTinDetail());
        }
        bindStringWithFreeValue(request, result, filingEntity::setResidenceCountryCode, FormValueParser::cleanCode,
                "filingInfo.filingEntity.residenceCountryCode",
                "filingInfo.filingEntity.residenceCountryCodeFree",
                "filingEntityResidenceCountryCode");
        bindString(request, result, filingEntity::setRole, FormValueParser::cleanCode,
                "filingInfo.filingEntity.role", "filingEntityRole");

        bindString(request, result, filingInfo::setMneGroupName,
                "filingInfo.mneGroupName", "mneGroupName");
        bindString(request, result, filingInfo::setAdditionalInfo,
                "filingInfo.additionalInfo", "additionalInfo");

        bindString(request, result, accountingInfo::setConsolidatedFinancialStatementType, FormValueParser::cleanCode,
                "filingInfo.accountingInfo.consolidatedFinancialStatementType",
                "consolidatedFinancialStatementType");
        bindString(request, result, accountingInfo::setFinancialAccountingStandard,
                "filingInfo.accountingInfo.financialAccountingStandard", "financialAccountingStandard");
        bindStringWithFreeValue(request, result, accountingInfo::setCurrencyCode, FormValueParser::cleanCode,
                "filingInfo.accountingInfo.currencyCode",
                "filingInfo.accountingInfo.currencyCodeFree",
                "currencyCode");

        bindLocalDate(request, result, period::setStartDate,
                "filingInfo.period.startDate", "periodStartDate");
        bindLocalDate(request, result, period::setEndDate,
                "filingInfo.period.endDate", "periodEndDate");

        return result;
    }

    public BindingResult bindGeneralSection(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        GeneralSection generalSection = ensureGeneralSection(draft);
        if (generalSection == null) {
            result.addMessage("WARNING - Le bloc GeneralSection n'a pas pu etre cree.");
            return result;
        }

        bindIntoDocSpec(request, result, ensureGeneralDocSpec(generalSection), "generalSection.docSpec",
                "docTypeIndic", "docRefId", "corrDocRefId");
        bindCountryCodeList(request, result, generalSection::setRecipientJurisdictionCodes,
                "generalSection.recipientJurisdictionCodes", "recipientJurisdictionCodes");
        bindBoolean(request, result, generalSection::setUnreportedChangesInCorporateStructure,
                "generalSection.unreportedChangesInCorporateStructure",
                "unreportedChangesInCorporateStructure");
        bindString(request, result, generalSection::setAdditionalInfo,
                "generalSection.additionalInfo", "additionalInfo");

        generalSection.setUltimateParentEntities(bindUltimateParentEntities(request));
        generalSection.setConstituentEntities(bindConstituentEntities(request));
        generalSection.setExcludedEntities(bindExcludedEntities(request));
        result.markChanged();
        return result;
    }

    public BindingResult applyGeneralSectionListAction(HttpServletRequest request, GlobeReturn draft, String action) {
        BindingResult result = bindGeneralSection(request, draft);
        GeneralSection generalSection = ensureGeneralSection(draft);
        if (generalSection == null) {
            result.addMessage("WARNING - Le bloc GeneralSection n'a pas pu etre cree.");
            return result;
        }

        String actionName = getActionName(action);
        List<Integer> indexes = getActionIndexes(action);
        switch (actionName) {
            case "add-upe" -> {
                generalSection.getUltimateParentEntities().add(createBlankUpe());
                result.addMessage("INFO - Une entite mere ultime a ete ajoutee.");
            }
            case "remove-upe" -> {
                removeAt(generalSection.getUltimateParentEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite mere ultime a ete supprimee.");
            }
            case "add-ce" -> {
                generalSection.getConstituentEntities().add(createBlankConstituentEntity());
                result.addMessage("INFO - Une entite constitutive a ete ajoutee.");
            }
            case "remove-ce" -> {
                removeAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite constitutive a ete supprimee.");
            }
            case "add-ownership" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    entity.getOwnerships().add(createBlankOwnership());
                    result.addMessage("INFO - Une detention a ete ajoutee.");
                }
            }
            case "remove-ownership" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    removeAt(entity.getOwnerships(), getIndex(indexes, 1));
                    result.addMessage("INFO - La detention a ete supprimee.");
                }
            }
            case "add-ownership-change" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    entity.getOwnershipChanges().add(new OwnershipChange());
                    result.addMessage("INFO - Un changement de detention a ete ajoute.");
                }
            }
            case "remove-ownership-change" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    removeAt(entity.getOwnershipChanges(), getIndex(indexes, 1));
                    result.addMessage("INFO - Le changement de detention a ete supprime.");
                }
            }
            case "add-pre-ownership" -> {
                OwnershipChange change = getOwnershipChange(generalSection, indexes);
                if (change != null) {
                    change.getPreOwnerships().add(createBlankPreOwnership());
                    result.addMessage("INFO - Une detention anterieure a ete ajoutee.");
                }
            }
            case "remove-pre-ownership" -> {
                OwnershipChange change = getOwnershipChange(generalSection, indexes);
                if (change != null) {
                    removeAt(change.getPreOwnerships(), getIndex(indexes, 2));
                    result.addMessage("INFO - La detention anterieure a ete supprimee.");
                }
            }
            case "add-excluded-entity" -> {
                generalSection.getExcludedEntities().add(new ExcludedEntity());
                result.addMessage("INFO - Une entite exclue a ete ajoutee.");
            }
            case "remove-excluded-entity" -> {
                removeAt(generalSection.getExcludedEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite exclue a ete supprimee.");
            }
            default -> result.addMessage("WARNING - Action de liste GeneralSection ignoree : " + actionName + ".");
        }
        result.markChanged();
        return result;
    }

    public BindingResult bindSummary(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindSummaries(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult bindSummaries(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindSummaries(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult applySummaryListAction(HttpServletRequest request, GlobeReturn draft, String action) {
        BindingResult result = bindSummaries(request, draft);
        List<Summary> summaries = ensureSummaries(draft);
        if (summaries == null) {
            result.addMessage("WARNING - La liste Summary n'a pas pu etre creee.");
            return result;
        }

        String actionName = getActionName(action);
        List<Integer> indexes = getActionIndexes(action);
        switch (actionName) {
            case "add-summary" -> {
                summaries.add(createBlankSummary());
                result.addMessage("INFO - Une synthese a ete ajoutee.");
            }
            case "remove-summary" -> {
                removeAt(summaries, getIndex(indexes, 0));
                result.addMessage("INFO - La synthese a ete supprimee.");
            }
            case "add-summary-taxing-right" -> {
                Summary summary = getAt(summaries, getIndex(indexes, 0));
                if (summary != null) {
                    summary.getTaxingRights().add(createBlankSummaryTaxingRight());
                    result.addMessage("INFO - Une juridiction avec droit a taxer a ete ajoutee.");
                }
            }
            case "remove-summary-taxing-right" -> {
                Summary summary = getAt(summaries, getIndex(indexes, 0));
                if (summary != null) {
                    removeAt(summary.getTaxingRights(), getIndex(indexes, 1));
                    result.addMessage("INFO - La juridiction avec droit a taxer a ete supprimee.");
                }
            }
            case "add-summary-additional-data-point" -> {
                Summary summary = getAt(summaries, getIndex(indexes, 0));
                if (summary != null) {
                    summary.getAdditionalDataPoints().add(new AdditionalDataPoint());
                    result.addMessage("INFO - Un AdditionalDataPoint Summary a ete ajoute.");
                }
            }
            case "remove-summary-additional-data-point" -> {
                Summary summary = getAt(summaries, getIndex(indexes, 0));
                if (summary != null) {
                    removeAt(summary.getAdditionalDataPoints(), getIndex(indexes, 1));
                    result.addMessage("INFO - L'AdditionalDataPoint Summary a ete supprime.");
                }
            }
            default -> result.addMessage("WARNING - Action de liste Summary ignoree : " + actionName + ".");
        }
        result.markChanged();
        return result;
    }

    public BindingResult bindJurisdictionSection(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindJurisdictionSections(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult bindJurisdictionSections(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindJurisdictionSections(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult applyJurisdictionSectionListAction(
            HttpServletRequest request,
            GlobeReturn draft,
            String action) {
        BindingResult result = bindJurisdictionSections(request, draft);
        List<JurisdictionSection> sections = ensureJurisdictionSections(draft);
        if (sections == null) {
            result.addMessage("WARNING - La liste JurisdictionSection n'a pas pu etre creee.");
            return result;
        }

        String actionName = getActionName(action);
        List<Integer> indexes = getActionIndexes(action);
        switch (actionName) {
            case "add-jurisdiction-section" -> {
                sections.add(createBlankJurisdictionSection());
                result.addMessage("INFO - Une section juridiction a ete ajoutee.");
            }
            case "remove-jurisdiction-section" -> {
                removeAt(sections, getIndex(indexes, 0));
                result.addMessage("INFO - La section juridiction a ete supprimee.");
            }
            case "add-jurisdiction-taxing-right" -> {
                JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
                if (section != null) {
                    section.getTaxingRights().add(createBlankTaxingRight());
                    result.addMessage("INFO - Une juridiction avec droit a taxer a ete ajoutee.");
                }
            }
            case "remove-jurisdiction-taxing-right" -> {
                JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
                if (section != null) {
                    removeAt(section.getTaxingRights(), getIndex(indexes, 1));
                    result.addMessage("INFO - Le droit a taxer a ete supprime.");
                }
            }
            case "add-jurisdiction-subgroup" -> {
                JurisdictionTaxingRight taxingRight = getTaxingRight(sections, indexes);
                if (taxingRight != null) {
                    taxingRight.getSubgroups().add(createBlankJurisdictionSubgroup());
                    result.addMessage("INFO - Un sous-groupe a ete ajoute.");
                }
            }
            case "remove-jurisdiction-subgroup" -> {
                JurisdictionTaxingRight taxingRight = getTaxingRight(sections, indexes);
                if (taxingRight != null) {
                    removeAt(taxingRight.getSubgroups(), getIndex(indexes, 2));
                    result.addMessage("INFO - Le sous-groupe a ete supprime.");
                }
            }
            case "add-etr" -> {
                JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
                if (section != null) {
                    ensureGlobeTax(section).getEtrs().add(createBlankEtr());
                    result.addMessage("INFO - Une entree ETR a ete ajoutee.");
                }
            }
            case "remove-etr" -> {
                JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
                GlobeTax globeTax = section != null ? section.getGlobeTax() : null;
                if (globeTax != null) {
                    removeAt(globeTax.getEtrs(), getIndex(indexes, 1));
                    result.addMessage("INFO - L'entree ETR a ete supprimee.");
                }
            }
            case "add-low-tax-ce" -> {
                LowTaxJurisdiction lowTaxJurisdiction = ensureLowTaxJurisdiction(
                        getAt(sections, getIndex(indexes, 0)));
                if (lowTaxJurisdiction != null) {
                    lowTaxJurisdiction.getLowTaxConstituentEntities().add(createBlankLowTaxConstituentEntity());
                    result.addMessage("INFO - Une LTCE a ete ajoutee.");
                }
            }
            case "remove-low-tax-ce" -> {
                LowTaxJurisdiction lowTaxJurisdiction = getLowTaxJurisdiction(sections, indexes);
                if (lowTaxJurisdiction != null) {
                    removeAt(lowTaxJurisdiction.getLowTaxConstituentEntities(), getIndex(indexes, 1));
                    result.addMessage("INFO - La LTCE a ete supprimee.");
                }
            }
            case "add-iir-allocation" -> {
                LowTaxConstituentEntity entity = getLowTaxConstituentEntity(sections, indexes);
                if (entity != null) {
                    entity.getIirAllocations().add(new IirAllocation());
                    result.addMessage("INFO - Une allocation IIR a ete ajoutee.");
                }
            }
            case "remove-iir-allocation" -> {
                LowTaxConstituentEntity entity = getLowTaxConstituentEntity(sections, indexes);
                if (entity != null) {
                    removeAt(entity.getIirAllocations(), getIndex(indexes, 2));
                    result.addMessage("INFO - L'allocation IIR a ete supprimee.");
                }
            }
            case "add-parent-entity-allocation" -> {
                IirAllocation allocation = getIirAllocation(sections, indexes);
                if (allocation != null) {
                    allocation.getParentEntities().add(createBlankParentEntityAllocation());
                    result.addMessage("INFO - Une allocation ParentEntity a ete ajoutee.");
                }
            }
            case "remove-parent-entity-allocation" -> {
                IirAllocation allocation = getIirAllocation(sections, indexes);
                if (allocation != null) {
                    removeAt(allocation.getParentEntities(), getIndex(indexes, 3));
                    result.addMessage("INFO - L'allocation ParentEntity a ete supprimee.");
                }
            }
            default -> result.addMessage("WARNING - Action de liste JurisdictionSection ignoree : "
                    + actionName + ".");
        }
        result.markChanged();
        return result;
    }

    private void bindSummaries(
            HttpServletRequest request,
            GlobeReturn draft,
            BindingResult result) {
        List<Summary> targetSummaries = ensureSummaries(draft);
        if (targetSummaries == null) {
            result.addMessage("WARNING - La liste Summary n'a pas pu etre creee.");
            return;
        }

        List<Summary> boundSummaries = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "summaries")) {
            boundSummaries.add(bindSummaryBlock(request, "summaries[" + index + "]"));
        }
        draft.setSummaries(boundSummaries);
    }

    private Summary bindSummaryBlock(HttpServletRequest request, String prefix) {
        Summary summary = new Summary();
        summary.setDocSpec(bindDocSpec(request, prefix + ".docSpec"));
        summary.setRecipientJurisdictionCodes(bindUpperCodeList(request, prefix + ".recipientJurisdictionCodes"));
        summary.setJurisdictionCode(FormValueParser.cleanCode(getParameter(request, prefix + ".jurisdictionCode")));
        summary.setSubgroup(bindOptionalJurisdictionSubgroup(request, prefix + ".subgroup"));
        summary.setTaxingRights(bindSummaryTaxingRights(request, prefix + ".taxingRights"));
        summary.setSafeHarbours(bindUpperCodeList(request, prefix + ".safeHarbours"));
        summary.setEtrRange(FormValueParser.cleanCode(getParameter(request, prefix + ".etrRange")));
        summary.setSbieNotApplicable(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".sbieNotApplicable")));
        summary.setSbieNoTopUpTax(FormValueParser.parseBoolean(getParameter(request, prefix + ".sbieNoTopUpTax")));
        summary.setQdmttTopUpTaxRange(FormValueParser.cleanCode(
                getParameter(request, prefix + ".qdmttTopUpTaxRange")));
        summary.setGlobeTopUpTaxRange(FormValueParser.cleanCode(
                getParameter(request, prefix + ".globeTopUpTaxRange")));
        summary.setAdditionalInfo(FormValueParser.clean(getParameter(request, prefix + ".additionalInfo")));
        summary.setAdditionalDataPoints(bindAdditionalDataPoints(request, prefix + ".additionalDataPoints"));
        return summary;
    }

    private List<SummaryTaxingRight> bindSummaryTaxingRights(HttpServletRequest request, String prefix) {
        List<SummaryTaxingRight> taxingRights = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            SummaryTaxingRight taxingRight = new SummaryTaxingRight();
            taxingRight.setJurisdictionName(FormValueParser.cleanCode(
                    getParameter(request, itemPrefix + ".jurisdictionName")));
            taxingRight.setDiffDomesticTut(FormValueParser.cleanCode(
                    getParameter(request, itemPrefix + ".diffDomesticTut")));
            taxingRights.add(taxingRight);
        }
        return taxingRights;
    }

    private void bindJurisdictionSections(
            HttpServletRequest request,
            GlobeReturn draft,
            BindingResult result) {
        List<JurisdictionSection> targetSections = ensureJurisdictionSections(draft);
        if (targetSections == null) {
            result.addMessage("WARNING - La liste JurisdictionSection n'a pas pu etre creee.");
            return;
        }

        List<JurisdictionSection> boundSections = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "jurisdictionSections")) {
            boundSections.add(bindJurisdictionSection(request, "jurisdictionSections[" + index + "]"));
        }
        draft.setJurisdictionSections(boundSections);
    }

    private JurisdictionSection bindJurisdictionSection(HttpServletRequest request, String prefix) {
        JurisdictionSection section = new JurisdictionSection();
        section.setDocSpec(bindDocSpec(request, prefix + ".docSpec"));
        section.setRecipientJurisdictionCodes(bindUpperCodeList(request, prefix + ".recipientJurisdictionCodes"));
        section.setJurisdictionCode(FormValueParser.cleanCode(getParameter(request, prefix + ".jurisdictionCode")));
        section.setTaxingRights(bindJurisdictionTaxingRights(request, prefix + ".taxingRights"));
        section.setLocalCurrencyCode(FormValueParser.cleanCode(getParameter(request, prefix + ".localCurrencyCode")));
        section.setSafeHarbourAndExclusion(bindSafeHarbourAndExclusion(request, prefix + ".safeHarbourAndExclusion"));
        section.setEtrComputation(bindEtrComputation(request, prefix + ".etrComputation"));
        section.setTopUpTaxComputation(bindTopUpTaxComputation(request, prefix + ".topUpTaxComputation"));
        section.setGlobeTax(bindGlobeTax(request, prefix + ".globeTax"));
        section.setLowTaxJurisdiction(bindLowTaxJurisdiction(request, prefix + ".lowTaxJurisdiction"));
        section.setAdditionalInfo(FormValueParser.clean(getParameter(request, prefix + ".additionalInfo")));
        return section;
    }

    private List<JurisdictionTaxingRight> bindJurisdictionTaxingRights(
            HttpServletRequest request,
            String prefix) {
        List<JurisdictionTaxingRight> taxingRights = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            JurisdictionTaxingRight taxingRight = new JurisdictionTaxingRight();
            taxingRight.setJurisdictionName(FormValueParser.cleanCode(
                    getParameter(request, itemPrefix + ".jurisdictionName")));
            taxingRight.setSubgroups(bindJurisdictionSubgroups(request, itemPrefix + ".subgroups"));
            taxingRight.setReportDifference(bindReportDifference(request, itemPrefix + ".reportDifference"));
            taxingRights.add(taxingRight);
        }
        return taxingRights;
    }

    private List<JurisdictionSubgroup> bindJurisdictionSubgroups(HttpServletRequest request, String prefix) {
        List<JurisdictionSubgroup> subgroups = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            subgroups.add(bindJurisdictionSubgroup(request, prefix + "[" + index + "]"));
        }
        return subgroups;
    }

    private JurisdictionSubgroup bindJurisdictionSubgroup(HttpServletRequest request, String prefix) {
        JurisdictionSubgroup subgroup = new JurisdictionSubgroup();
        subgroup.setTin(bindTin(request, prefix + ".tin"));
        subgroup.setTypeOfSubGroups(bindUpperCodeList(request, prefix + ".typeOfSubGroups"));
        return subgroup;
    }

    private JurisdictionSubgroup bindOptionalJurisdictionSubgroup(HttpServletRequest request, String prefix) {
        JurisdictionSubgroup subgroup = bindJurisdictionSubgroup(request, prefix);
        return subgroup.hasAnyValue() ? subgroup : null;
    }

    private ReportDifference bindReportDifference(HttpServletRequest request, String prefix) {
        ReportDifference difference = new ReportDifference();
        difference.setEtrDifference(parseReadablePercentage(getParameter(request, prefix + ".etrDifference")));
        difference.setAdjustedCoveredTaxDifference(
                bindAdjustedCoveredTaxDifference(request, prefix + ".adjustedCoveredTaxDifference"));
        difference.setNetGlobeDifference(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".netGlobeDifference")));
        difference.setSbieDifference(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".sbieDifference")));
        difference.setAdditionalCurrentTopUpTaxDifference(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".additionalCurrentTopUpTaxDifference")));
        difference.setTopUpTaxDifference(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".topUpTaxDifference")));
        difference.setElectionsDifference(FormValueParser.clean(
                getParameter(request, prefix + ".electionsDifference")));
        difference.setQrtcIncome(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".qrtcIncome")));
        difference.setExcessNegativeTaxCarryForward(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".excessNegativeTaxCarryForward")));
        difference.setTransitionDifference(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".transitionDifference")));
        return difference.hasAnyValue() ? difference : null;
    }

    private AdjustedCoveredTaxDifference bindAdjustedCoveredTaxDifference(
            HttpServletRequest request,
            String prefix) {
        AdjustedCoveredTaxDifference difference = new AdjustedCoveredTaxDifference();
        difference.setAggregateCurrentTaxExpense(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".aggregateCurrentTaxExpense")));
        difference.setQrtcExpense(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".qrtcExpense")));
        difference.setOtherTaxCredits(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".otherTaxCredits")));
        difference.setDeferredTaxExpense(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".deferredTaxExpense")));
        return difference.hasAnyValue() ? difference : null;
    }

    private GlobeTax bindGlobeTax(HttpServletRequest request, String prefix) {
        GlobeTax globeTax = new GlobeTax();
        globeTax.setEtrs(bindEtrs(request, prefix + ".etrs"));
        globeTax.setInitialInternationalActivity(
                bindInitialInternationalActivity(request, prefix + ".initialInternationalActivity"));
        return globeTax;
    }

    private List<Etr> bindEtrs(HttpServletRequest request, String prefix) {
        List<Etr> etrs = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            etrs.add(bindEtr(request, prefix + "[" + index + "]"));
        }
        return etrs;
    }

    private Etr bindEtr(HttpServletRequest request, String prefix) {
        Etr etr = new Etr();
        etr.setSubgroup(bindOptionalJurisdictionSubgroup(request, prefix + ".subgroup"));
        etr.setEtrStatus(bindEtrStatus(request, prefix + ".etrStatus"));
        etr.setElection(bindEtrElection(request, prefix + ".election"));
        return etr;
    }

    private EtrStatus bindEtrStatus(HttpServletRequest request, String prefix) {
        EtrStatus status = new EtrStatus();
        status.setEtrException(bindEtrException(request, prefix + ".etrException"));
        status.setEtrComputation(bindEtrComputation(request, prefix + ".etrComputation"));
        return status.hasAnyValue() ? status : null;
    }

    private EtrException bindEtrException(HttpServletRequest request, String prefix) {
        EtrException exception = new EtrException();
        exception.setDeMinimisSimplifiedNmceCalculation(
                bindDeMinimisSimplifiedNmceCalculation(
                        request,
                        prefix + ".deMinimisSimplifiedNmceCalculation"));
        exception.setTransitionalCbcrSafeHarbour(
                bindTransitionalCbcrSafeHarbour(request, prefix + ".transitionalCbcrSafeHarbour"));
        exception.setUtprSafeHarbour(bindUtprSafeHarbour(request, prefix + ".utprSafeHarbour"));
        return exception.hasAnyValue() ? exception : null;
    }

    private DeMinimisSimplifiedNmceCalculation bindDeMinimisSimplifiedNmceCalculation(
            HttpServletRequest request,
            String prefix) {
        DeMinimisSimplifiedNmceCalculation calculation = new DeMinimisSimplifiedNmceCalculation();
        calculation.setBasis(FormValueParser.cleanCode(getParameter(request, prefix + ".basis")));
        calculation.setRevenue(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".revenue")));
        calculation.setGlobeRevenue(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".globeRevenue")));
        calculation.setNetGlobeIncome(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".netGlobeIncome")));
        calculation.setFinancialAccountingNetIncomeOrLoss(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".financialAccountingNetIncomeOrLoss")));
        return calculation.hasAnyValue() ? calculation : null;
    }

    private TransitionalCbcrSafeHarbour bindTransitionalCbcrSafeHarbour(
            HttpServletRequest request,
            String prefix) {
        TransitionalCbcrSafeHarbour safeHarbour = new TransitionalCbcrSafeHarbour();
        safeHarbour.setRevenue(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".revenue")));
        safeHarbour.setProfit(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".profit")));
        safeHarbour.setIncomeTax(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".incomeTax")));
        return safeHarbour.hasAnyValue() ? safeHarbour : null;
    }

    private UtprSafeHarbour bindUtprSafeHarbour(HttpServletRequest request, String prefix) {
        UtprSafeHarbour safeHarbour = new UtprSafeHarbour();
        safeHarbour.setCitRate(parseReadablePercentage(getParameter(request, prefix + ".citRate")));
        return safeHarbour.hasAnyValue() ? safeHarbour : null;
    }

    private EtrElection bindEtrElection(HttpServletRequest request, String prefix) {
        EtrElection election = new EtrElection();
        election.setSimplifiedReporting(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".simplifiedReporting")));
        election.setElectionDetails(FormValueParser.clean(getParameter(request, prefix + ".electionDetails")));
        return election.hasAnyValue() ? election : null;
    }

    private InitialInternationalActivity bindInitialInternationalActivity(
            HttpServletRequest request,
            String prefix) {
        InitialInternationalActivity activity = new InitialInternationalActivity();
        activity.setStartDate(FormValueParser.parseLocalDate(getParameter(request, prefix + ".startDate")));
        activity.setReferenceJurisdictionCode(FormValueParser.cleanCode(
                getParameter(request, prefix + ".referenceJurisdictionCode")));
        activity.setReferenceTangibleAssetValue(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".referenceTangibleAssetValue")));
        activity.setOtherJurisdictions(bindInitialInternationalActivityJurisdictions(
                request,
                prefix + ".otherJurisdictions"));
        activity.setNumberOfJurisdictions(parseInteger(getParameter(request, prefix + ".numberOfJurisdictions")));
        activity.setSumTangibleAssetValue(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".sumTangibleAssetValue")));
        return activity.hasAnyValue() ? activity : null;
    }

    private List<InitialInternationalActivityJurisdiction> bindInitialInternationalActivityJurisdictions(
            HttpServletRequest request,
            String prefix) {
        List<InitialInternationalActivityJurisdiction> jurisdictions = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            InitialInternationalActivityJurisdiction jurisdiction =
                    new InitialInternationalActivityJurisdiction();
            jurisdiction.setJurisdictionCode(FormValueParser.cleanCode(
                    getParameter(request, itemPrefix + ".jurisdictionCode")));
            jurisdiction.setTangibleAssetValue(FormValueParser.parseBigDecimal(
                    getParameter(request, itemPrefix + ".tangibleAssetValue")));
            if (jurisdiction.hasAnyValue()) {
                jurisdictions.add(jurisdiction);
            }
        }
        return jurisdictions;
    }

    private LowTaxJurisdiction bindLowTaxJurisdiction(HttpServletRequest request, String prefix) {
        LowTaxJurisdiction lowTaxJurisdiction = new LowTaxJurisdiction();
        lowTaxJurisdiction.setTopUpTaxAmount(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".topUpTaxAmount")));
        lowTaxJurisdiction.setLowTaxConstituentEntities(
                bindLowTaxConstituentEntities(request, prefix + ".lowTaxConstituentEntities"));
        lowTaxJurisdiction.setUtpr(bindUtprJurisdiction(request, prefix + ".utpr"));
        return lowTaxJurisdiction.hasAnyValue() ? lowTaxJurisdiction : null;
    }

    private List<LowTaxConstituentEntity> bindLowTaxConstituentEntities(
            HttpServletRequest request,
            String prefix) {
        List<LowTaxConstituentEntity> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            LowTaxConstituentEntity entity = new LowTaxConstituentEntity();
            entity.setTin(bindTin(request, itemPrefix + ".tin"));
            entity.setIirAllocations(bindIirAllocations(request, itemPrefix + ".iirAllocations"));
            entities.add(entity);
        }
        return entities;
    }

    private List<IirAllocation> bindIirAllocations(HttpServletRequest request, String prefix) {
        List<IirAllocation> allocations = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            IirAllocation allocation = new IirAllocation();
            allocation.setNetGlobeIncome(FormValueParser.parseBigDecimal(
                    getParameter(request, itemPrefix + ".netGlobeIncome")));
            allocation.setTopUpTax(FormValueParser.parseBigDecimal(getParameter(request, itemPrefix + ".topUpTax")));
            allocation.setParentEntities(bindParentEntityAllocations(request, itemPrefix + ".parentEntities"));
            allocations.add(allocation);
        }
        return allocations;
    }

    private List<ParentEntityAllocation> bindParentEntityAllocations(HttpServletRequest request, String prefix) {
        List<ParentEntityAllocation> allocations = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            ParentEntityAllocation allocation = new ParentEntityAllocation();
            String residenceCountryCode = FormValueParser.cleanCode(
                    getParameter(request, itemPrefix + ".residenceCountryCode"));
            allocation.setResidenceCountryCode(residenceCountryCode);
            allocation.setTin(bindTin(
                    request,
                    itemPrefix + ".tin",
                    frenchIdentifierService.isFrance(residenceCountryCode)));
            allocation.setOtherOwnershipAllocation(FormValueParser.parseBigDecimal(
                    getParameter(request, itemPrefix + ".otherOwnershipAllocation")));
            allocation.setInclusionRatio(parseReadablePercentage(
                    getParameter(request, itemPrefix + ".inclusionRatio")));
            allocation.setTopUpTaxShare(FormValueParser.parseBigDecimal(
                    getParameter(request, itemPrefix + ".topUpTaxShare")));
            allocation.setIirOffset(FormValueParser.parseBigDecimal(
                    getParameter(request, itemPrefix + ".iirOffset")));
            allocation.setTopUpTax(FormValueParser.parseBigDecimal(getParameter(request, itemPrefix + ".topUpTax")));
            allocations.add(allocation);
        }
        return allocations;
    }

    private UtprJurisdiction bindUtprJurisdiction(HttpServletRequest request, String prefix) {
        UtprJurisdiction utpr = new UtprJurisdiction();
        utpr.setMode(FormValueParser.cleanUpper(getParameter(request, prefix + ".mode")));
        utpr.setCitRate(parseReadablePercentage(getParameter(request, prefix + ".citRate")));
        utpr.setTotalUtprTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".totalUtprTopUpTax")));
        utpr.setArticle251TopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".article251TopUpTax")));
        return utpr.hasAnyValue() ? utpr : null;
    }

    private SafeHarbourAndExclusion bindSafeHarbourAndExclusion(HttpServletRequest request, String prefix) {
        SafeHarbourAndExclusion safeHarbour = new SafeHarbourAndExclusion();
        safeHarbour.setSelectedSafeHarbour(FormValueParser.cleanCode(
                getParameter(request, prefix + ".selectedSafeHarbour")));
        safeHarbour.setDeMinimisElection(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".deMinimisElection")));
        safeHarbour.setTransitionalCbcrSafeHarbour(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".transitionalCbcrSafeHarbour")));
        safeHarbour.setTransitionalUtprSafeHarbour(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".transitionalUtprSafeHarbour")));
        safeHarbour.setQdmttSafeHarbour(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".qdmttSafeHarbour")));
        safeHarbour.setInitialPhaseOfInternationalActivity(FormValueParser.parseBoolean(
                getParameter(request, prefix + ".initialPhaseOfInternationalActivity")));
        return hasSafeHarbourValue(safeHarbour) ? safeHarbour : null;
    }

    private EtrComputation bindEtrComputation(HttpServletRequest request, String prefix) {
        EtrComputation computation = new EtrComputation();
        computation.setFinancialAccountingNetIncomeOrLoss(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".financialAccountingNetIncomeOrLoss")));
        computation.setGlobeIncomeOrLoss(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".globeIncomeOrLoss")));
        computation.setAdjustedCoveredTaxes(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".adjustedCoveredTaxes")));
        computation.setEffectiveTaxRate(parseReadablePercentage(
                getParameter(request, prefix + ".effectiveTaxRate")));
        computation.setSubstanceBasedIncomeExclusion(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".substanceBasedIncomeExclusion")));
        computation.setAdditionalTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".additionalTopUpTax")));
        return hasEtrComputationValue(computation) ? computation : null;
    }

    private TopUpTaxComputation bindTopUpTaxComputation(HttpServletRequest request, String prefix) {
        TopUpTaxComputation computation = new TopUpTaxComputation();
        computation.setQdmttTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".qdmttTopUpTax")));
        computation.setGlobeTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".globeTopUpTax")));
        computation.setDomesticTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".domesticTopUpTax")));
        computation.setAllocatedTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".allocatedTopUpTax")));
        computation.setResidualTopUpTax(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".residualTopUpTax")));
        return hasTopUpTaxComputationValue(computation) ? computation : null;
    }

    public BindingResult bindUtprAttribution(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindUtprAttributions(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult bindUtprAttributions(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        bindUtprAttributions(request, draft, result);
        result.markChanged();
        return result;
    }

    public BindingResult applyUtprAttributionListAction(
            HttpServletRequest request,
            GlobeReturn draft,
            String action) {
        BindingResult result = bindUtprAttributions(request, draft);
        List<UTPRAttribution> attributions = ensureUtprAttributions(draft);
        if (attributions == null) {
            result.addMessage("WARNING - La liste UTPRAttribution n'a pas pu etre creee.");
            return result;
        }

        String actionName = getActionName(action);
        List<Integer> indexes = getActionIndexes(action);
        switch (actionName) {
            case "add-utpr-attribution" -> {
                attributions.add(createBlankUtprAttribution());
                result.addMessage("INFO - Un bloc UTPRAttribution a ete ajoute.");
            }
            case "remove-utpr-attribution" -> {
                removeAt(attributions, getIndex(indexes, 0));
                result.addMessage("INFO - Le bloc UTPRAttribution a ete supprime.");
            }
            case "add-utpr-attribution-line" -> {
                UTPRAttribution attribution = getUtprAttribution(attributions, indexes);
                if (attribution != null) {
                    attribution.getAttributionLines().add(createBlankUtprAttributionLine());
                    result.addMessage("INFO - Une ligne d'attribution UTPR a ete ajoutee.");
                }
            }
            case "remove-utpr-attribution-line" -> {
                UTPRAttribution attribution = getUtprAttribution(attributions, indexes);
                if (attribution != null) {
                    removeAt(attribution.getAttributionLines(), getIndex(indexes, 1));
                    result.addMessage("INFO - La ligne d'attribution UTPR a ete supprimee.");
                }
            }
            case "add-utpr-additional-data-point" -> {
                UTPRAttribution attribution = getUtprAttribution(attributions, indexes);
                if (attribution != null) {
                    attribution.getAdditionalDataPoints().add(new AdditionalDataPoint());
                    result.addMessage("INFO - Un AdditionalDataPoint UTPR a ete ajoute.");
                }
            }
            case "remove-utpr-additional-data-point" -> {
                UTPRAttribution attribution = getUtprAttribution(attributions, indexes);
                if (attribution != null) {
                    removeAt(attribution.getAdditionalDataPoints(), getIndex(indexes, 1));
                    result.addMessage("INFO - L'AdditionalDataPoint UTPR a ete supprime.");
                }
            }
            default -> result.addMessage("WARNING - Action de liste UTPRAttribution ignoree : "
                    + actionName + ".");
        }
        result.markChanged();
        return result;
    }

    private void bindUtprAttributions(
            HttpServletRequest request,
            GlobeReturn draft,
            BindingResult result) {
        List<UTPRAttribution> targetAttributions = ensureUtprAttributions(draft);
        if (targetAttributions == null) {
            result.addMessage("WARNING - La liste UTPRAttribution n'a pas pu etre creee.");
            return;
        }

        List<UTPRAttribution> boundAttributions = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "utprAttributions")) {
            boundAttributions.add(bindUtprAttribution(request, "utprAttributions[" + index + "]"));
        }
        draft.setUtprAttributions(boundAttributions);
    }

    private UTPRAttribution bindUtprAttribution(HttpServletRequest request, String prefix) {
        UTPRAttribution attribution = new UTPRAttribution();
        attribution.setDocSpec(bindDocSpec(request, prefix + ".docSpec"));
        attribution.setRecipientJurisdictionCodes(bindUpperCodeList(
                request,
                prefix + ".recipientJurisdictionCodes"));
        attribution.setAttributionLines(bindUtprAttributionLines(request, prefix + ".attributionLines"));
        attribution.setAdditionalDataPoints(bindAdditionalDataPoints(request, prefix + ".additionalDataPoints"));
        return attribution;
    }

    private List<UtprAttributionLine> bindUtprAttributionLines(HttpServletRequest request, String prefix) {
        List<UtprAttributionLine> lines = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            lines.add(bindUtprAttributionLine(request, prefix + "[" + index + "]"));
        }
        return lines;
    }

    private UtprAttributionLine bindUtprAttributionLine(HttpServletRequest request, String prefix) {
        UtprAttributionLine line = new UtprAttributionLine();
        line.setJurisdictionCode(FormValueParser.cleanCode(getParameter(request, prefix + ".jurisdictionCode")));
        line.setUtprTopUpTaxCarryForward(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".utprTopUpTaxCarryForward")));
        line.setEmployees(FormValueParser.parseBigDecimal(getParameter(request, prefix + ".employees")));
        line.setTangibleAssetValue(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".tangibleAssetValue")));
        line.setUtprPercentage(parseReadablePercentage(getParameter(request, prefix + ".utprPercentage")));
        line.setAllocatedTopUpTaxAmount(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".allocatedTopUpTaxAmount")));
        line.setAdditionalCashTaxExpense(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".additionalCashTaxExpense")));
        line.setUtprTopUpTaxCarriedForward(FormValueParser.parseBigDecimal(
                getParameter(request, prefix + ".utprTopUpTaxCarriedForward")));
        return line;
    }

    private List<AdditionalDataPoint> bindAdditionalDataPoints(HttpServletRequest request, String prefix) {
        List<AdditionalDataPoint> points = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            String itemPrefix = prefix + "[" + index + "]";
            AdditionalDataPoint point = new AdditionalDataPoint();
            point.setDescription(FormValueParser.clean(getParameter(request, itemPrefix + ".description")));
            point.setAmount(FormValueParser.parseBigDecimal(getParameter(request, itemPrefix + ".amount")));
            point.setPercentage(parseReadablePercentage(getParameter(request, itemPrefix + ".percentage")));
            point.setText(FormValueParser.clean(getParameter(request, itemPrefix + ".text")));
            point.setBooleanValue(FormValueParser.parseBoolean(getParameter(request, itemPrefix + ".booleanValue")));
            points.add(point);
        }
        return points;
    }

    private BindingResult bindNonEditableStep(GlobeWorkflowStep step) {
        BindingResult result = new BindingResult();
        result.addMessage("INFO - L'etape " + step.getLabel() + " ne contient pas encore de formulaire detaille.");
        return result;
    }

    private MessageSpec ensureMessageSpec(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getMessageSpec() == null) {
            draft.setMessageSpec(new MessageSpec());
        }
        return draft.getMessageSpec();
    }

    private FilingInfo ensureFilingInfo(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getFilingInfo() == null) {
            draft.setFilingInfo(new FilingInfo());
        }
        return draft.getFilingInfo();
    }

    private FilingEntity ensureFilingEntity(FilingInfo filingInfo) {
        if (filingInfo.getFilingEntity() == null) {
            filingInfo.setFilingEntity(new FilingEntity());
        }
        return filingInfo.getFilingEntity();
    }

    private AccountingInfo ensureAccountingInfo(FilingInfo filingInfo) {
        if (filingInfo.getAccountingInfo() == null) {
            filingInfo.setAccountingInfo(new AccountingInfo());
        }
        return filingInfo.getAccountingInfo();
    }

    private ReportingPeriod ensureReportingPeriod(FilingInfo filingInfo) {
        if (filingInfo.getPeriod() == null) {
            filingInfo.setPeriod(new ReportingPeriod());
        }
        return filingInfo.getPeriod();
    }

    private DocSpec ensureFilingDocSpec(FilingInfo filingInfo) {
        if (filingInfo.getDocSpec() == null) {
            filingInfo.setDocSpec(new DocSpec());
        }
        return filingInfo.getDocSpec();
    }

    private GeneralSection ensureGeneralSection(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getGeneralSection() == null) {
            draft.setGeneralSection(new GeneralSection());
        }
        return draft.getGeneralSection();
    }

    private DocSpec ensureGeneralDocSpec(GeneralSection generalSection) {
        if (generalSection.getDocSpec() == null) {
            generalSection.setDocSpec(new DocSpec());
        }
        return generalSection.getDocSpec();
    }

    private List<JurisdictionSection> ensureJurisdictionSections(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getJurisdictionSections() == null) {
            draft.setJurisdictionSections(new ArrayList<>());
        }
        return draft.getJurisdictionSections();
    }

    private List<Summary> ensureSummaries(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getSummaries() == null) {
            draft.setSummaries(new ArrayList<>());
        }
        return draft.getSummaries();
    }

    private List<UTPRAttribution> ensureUtprAttributions(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getUtprAttributions() == null) {
            draft.setUtprAttributions(new ArrayList<>());
        }
        return draft.getUtprAttributions();
    }

    private DocSpec bindDocSpec(HttpServletRequest request, String prefix) {
        DocSpec docSpec = new DocSpec();
        docSpec.setDocTypeIndic(FormValueParser.cleanCode(getParameter(request, prefix + ".docTypeIndic")));
        docSpec.setDocRefId(FormValueParser.cleanIdentifier(getParameter(request, prefix + ".docRefId")));
        docSpec.setCorrDocRefId(FormValueParser.cleanIdentifier(getParameter(request, prefix + ".corrDocRefId")));
        return docSpec;
    }

    private void bindIntoDocSpec(
            HttpServletRequest request,
            BindingResult result,
            DocSpec docSpec,
            String prefix,
            String docTypeIndicAlias,
            String docRefIdAlias,
            String corrDocRefIdAlias) {
        if (docSpec == null) {
            return;
        }
        bindString(request, result, docSpec::setDocTypeIndic, FormValueParser::cleanCode,
                prefix + ".docTypeIndic", docTypeIndicAlias);
        bindString(request, result, docSpec::setDocRefId, FormValueParser::cleanIdentifier,
                prefix + ".docRefId", docRefIdAlias);
        bindString(request, result, docSpec::setCorrDocRefId, FormValueParser::cleanIdentifier,
                prefix + ".corrDocRefId", corrDocRefIdAlias);
    }

    private List<Upe> bindUltimateParentEntities(HttpServletRequest request) {
        List<Upe> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.ultimateParentEntities")) {
            String prefix = "generalSection.ultimateParentEntities[" + index + "]";
            Upe entity = new Upe();
            entity.setIdentification(bindEntityIdentification(request, prefix + ".identification"));
            entity.setExcludedEntity(FormValueParser.parseBoolean(getParameter(request, prefix + ".excludedEntity")));
            entity.setExcludedUpeStatus(FormValueParser.cleanCode(getParameter(request, prefix + ".excludedUpeStatus")));
            entity.setArticle1035JurisdictionCode(
                    FormValueParser.cleanCode(getParameter(request, prefix + ".article1035JurisdictionCode")));
            entities.add(entity);
        }
        return entities;
    }

    private List<ConstituentEntity> bindConstituentEntities(HttpServletRequest request) {
        List<ConstituentEntity> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.constituentEntities")) {
            String prefix = "generalSection.constituentEntities[" + index + "]";
            ConstituentEntity entity = new ConstituentEntity();
            entity.setIdentification(bindEntityIdentification(request, prefix + ".identification"));
            entity.setOwnershipChanges(bindOwnershipChanges(request, prefix + ".ownershipChanges"));
            entity.setOwnerships(bindOwnerships(request, prefix + ".ownerships"));
            entity.setQiir(bindQiir(request, prefix + ".qiir"));
            entity.setQutpr(bindQutpr(request, prefix + ".qutpr"));
            entities.add(entity);
        }
        return entities;
    }

    private List<ExcludedEntity> bindExcludedEntities(HttpServletRequest request) {
        List<ExcludedEntity> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.excludedEntities")) {
            String prefix = "generalSection.excludedEntities[" + index + "]";
            entities.add(bindExcludedEntity(request, prefix));
        }
        return entities;
    }

    private EntityIdentification bindEntityIdentification(HttpServletRequest request, String prefix) {
        EntityIdentification identification = new EntityIdentification();
        identification.setName(FormValueParser.clean(getParameter(request, prefix + ".name")));
        identification.setResidenceCountryCodes(bindUpperCodeList(request, prefix + ".residenceCountryCodes"));
        identification.setTins(bindTinList(
                request,
                prefix + ".tins",
                containsFrance(identification.getResidenceCountryCodes())));
        identification.setRules(bindUpperCodeList(request, prefix + ".rules"));
        identification.setGlobeStatuses(bindUpperCodeList(request, prefix + ".globeStatuses"));
        return identification;
    }

    private List<Tin> bindTinList(HttpServletRequest request, String prefix) {
        return bindTinList(request, prefix, false);
    }

    private List<Tin> bindTinList(HttpServletRequest request, String prefix, boolean preferFrenchDefaults) {
        List<Tin> tins = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            tins.add(bindTin(request, prefix + "[" + index + "]", preferFrenchDefaults));
        }
        return tins;
    }

    private Tin bindTin(HttpServletRequest request, String prefix) {
        return bindTin(request, prefix, false);
    }

    private Tin bindTin(HttpServletRequest request, String prefix, boolean preferFrenchDefaults) {
        Tin tin = new Tin();
        tin.setValue(FormValueParser.cleanIdentifier(getParameter(request, prefix + ".value", prefix)));
        tin.setIssuedBy(FormValueParser.cleanCode(getParameter(request, prefix + ".issuedBy")));
        tin.setTypeOfTin(FormValueParser.cleanCode(getParameter(request, prefix + ".typeOfTin")));
        tin.setUnknown(FormValueParser.parseBoolean(getParameter(request, prefix + ".unknown")));
        applyFrenchTinDefaultsIfApplicable(tin, preferFrenchDefaults);
        return tin;
    }

    private List<Ownership> bindOwnerships(HttpServletRequest request, String prefix) {
        List<Ownership> ownerships = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            ownerships.add(bindOwnership(request, prefix + "[" + index + "]"));
        }
        return ownerships;
    }

    private Ownership bindOwnership(HttpServletRequest request, String prefix) {
        Ownership ownership = new Ownership();
        ownership.setOwnershipType(FormValueParser.cleanCode(getParameter(request, prefix + ".ownershipType")));
        ownership.setOwnerTinDetail(bindTin(request, prefix + ".ownerTinDetail"));
        ownership.setOwnershipPercentage(parseReadablePercentage(getParameter(request, prefix + ".ownershipPercentage")));
        return ownership;
    }

    private List<OwnershipChange> bindOwnershipChanges(HttpServletRequest request, String prefix) {
        List<OwnershipChange> changes = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            changes.add(bindOwnershipChange(request, prefix + "[" + index + "]"));
        }
        return changes;
    }

    private OwnershipChange bindOwnershipChange(HttpServletRequest request, String prefix) {
        OwnershipChange change = new OwnershipChange();
        change.setChangeDate(FormValueParser.parseLocalDate(getParameter(request, prefix + ".changeDate")));
        change.setPreGlobeStatuses(bindUpperCodeList(request, prefix + ".preGlobeStatuses"));
        change.setPreOwnerships(bindPreOwnerships(request, prefix + ".preOwnerships"));
        return change;
    }

    private List<PreOwnership> bindPreOwnerships(HttpServletRequest request, String prefix) {
        List<PreOwnership> ownerships = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            ownerships.add(bindPreOwnership(request, prefix + "[" + index + "]"));
        }
        return ownerships;
    }

    private PreOwnership bindPreOwnership(HttpServletRequest request, String prefix) {
        PreOwnership ownership = new PreOwnership();
        ownership.setOwnershipType(FormValueParser.cleanCode(getParameter(request, prefix + ".ownershipType")));
        ownership.setTin(bindTin(request, prefix + ".tin"));
        ownership.setPreOwnershipPercentage(
                parseReadablePercentage(getParameter(request, prefix + ".preOwnershipPercentage")));
        return ownership;
    }

    private Qiir bindQiir(HttpServletRequest request, String prefix) {
        Qiir qiir = new Qiir();
        qiir.setPopeIpe(FormValueParser.cleanCode(getParameter(request, prefix + ".popeIpe")));
        qiir.setException(bindQiirException(request, prefix + ".exception"));
        return qiir.hasAnyValue() ? qiir : null;
    }

    private QiirException bindQiirException(HttpServletRequest request, String prefix) {
        QiirException exception = new QiirException();
        String exceptionRule = FormValueParser.cleanUpper(getParameter(request, prefix + ".exceptionRule"));
        exception.setExceptionRule(exceptionRule);
        exception.setArt213(QiirException.RULE_ART_2_1_3.equals(exceptionRule)
                ? Boolean.TRUE
                : FormValueParser.parseBoolean(getParameter(request, prefix + ".art213")));
        exception.setArt215(QiirException.RULE_ART_2_1_5.equals(exceptionRule)
                ? Boolean.TRUE
                : FormValueParser.parseBoolean(getParameter(request, prefix + ".art215")));
        exception.setTin(bindTin(request, prefix + ".tin"));
        return exception.hasAnyValue() ? exception : null;
    }

    private Qutpr bindQutpr(HttpServletRequest request, String prefix) {
        Qutpr qutpr = new Qutpr();
        qutpr.setArt93(FormValueParser.parseBoolean(getParameter(request, prefix + ".art93")));
        qutpr.setAggregateOwnership(parseReadablePercentage(getParameter(request, prefix + ".aggregateOwnership")));
        qutpr.setUpeOwnership(FormValueParser.parseBoolean(getParameter(request, prefix + ".upeOwnership")));
        return qutpr.hasAnyValue() ? qutpr : null;
    }

    private ExcludedEntity bindExcludedEntity(HttpServletRequest request, String prefix) {
        ExcludedEntity entity = new ExcludedEntity();
        entity.setName(FormValueParser.clean(getParameter(request, prefix + ".name")));
        entity.setType(FormValueParser.cleanCode(getParameter(request, prefix + ".type")));
        entity.setChangedSincePreviousYear(
                FormValueParser.parseBoolean(getParameter(request, prefix + ".changedSincePreviousYear")));
        return entity;
    }

    private List<String> bindUpperCodeList(HttpServletRequest request, String parameterName) {
        return toUpperCaseValues(FormValueParser.parseStringList(getParameterValues(request, parameterName)));
    }

    private BigDecimal parseReadablePercentage(String value) {
        BigDecimal percentage = FormValueParser.parseBigDecimal(value);
        if (percentage == null) {
            return null;
        }
        return percentage.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    private Integer parseInteger(String value) {
        String cleanValue = FormValueParser.clean(value);
        if (cleanValue == null) {
            return null;
        }
        try {
            return Integer.valueOf(cleanValue);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Upe createBlankUpe() {
        Upe upe = new Upe();
        upe.setIdentification(new EntityIdentification());
        upe.setExcludedEntity(Boolean.FALSE);
        return upe;
    }

    private ConstituentEntity createBlankConstituentEntity() {
        ConstituentEntity entity = new ConstituentEntity();
        entity.setIdentification(new EntityIdentification());
        return entity;
    }

    private Ownership createBlankOwnership() {
        Ownership ownership = new Ownership();
        ownership.setOwnerTinDetail(new Tin());
        return ownership;
    }

    private PreOwnership createBlankPreOwnership() {
        PreOwnership ownership = new PreOwnership();
        ownership.setTin(new Tin());
        return ownership;
    }

    private JurisdictionSection createBlankJurisdictionSection() {
        JurisdictionSection section = new JurisdictionSection();
        section.setDocSpec(new DocSpec());
        section.setGlobeTax(new GlobeTax());
        return section;
    }

    private JurisdictionTaxingRight createBlankTaxingRight() {
        JurisdictionTaxingRight taxingRight = new JurisdictionTaxingRight();
        return taxingRight;
    }

    private JurisdictionSubgroup createBlankJurisdictionSubgroup() {
        JurisdictionSubgroup subgroup = new JurisdictionSubgroup();
        subgroup.setTin(new Tin());
        return subgroup;
    }

    private Summary createBlankSummary() {
        Summary summary = new Summary();
        summary.setDocSpec(new DocSpec());
        return summary;
    }

    private SummaryTaxingRight createBlankSummaryTaxingRight() {
        return new SummaryTaxingRight();
    }

    private Etr createBlankEtr() {
        Etr etr = new Etr();
        etr.setEtrStatus(new EtrStatus());
        return etr;
    }

    private LowTaxConstituentEntity createBlankLowTaxConstituentEntity() {
        LowTaxConstituentEntity entity = new LowTaxConstituentEntity();
        entity.setTin(new Tin());
        return entity;
    }

    private ParentEntityAllocation createBlankParentEntityAllocation() {
        ParentEntityAllocation allocation = new ParentEntityAllocation();
        allocation.setTin(new Tin());
        return allocation;
    }

    private UTPRAttribution createBlankUtprAttribution() {
        UTPRAttribution attribution = new UTPRAttribution();
        attribution.setDocSpec(new DocSpec());
        return attribution;
    }

    private UtprAttributionLine createBlankUtprAttributionLine() {
        return new UtprAttributionLine();
    }

    private OwnershipChange getOwnershipChange(GeneralSection generalSection, List<Integer> indexes) {
        ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
        return entity != null ? getAt(entity.getOwnershipChanges(), getIndex(indexes, 1)) : null;
    }

    private GlobeTax ensureGlobeTax(JurisdictionSection section) {
        if (section == null) {
            return null;
        }
        if (section.getGlobeTax() == null) {
            section.setGlobeTax(new GlobeTax());
        }
        return section.getGlobeTax();
    }

    private LowTaxJurisdiction ensureLowTaxJurisdiction(JurisdictionSection section) {
        if (section == null) {
            return null;
        }
        if (section.getLowTaxJurisdiction() == null) {
            section.setLowTaxJurisdiction(new LowTaxJurisdiction());
        }
        return section.getLowTaxJurisdiction();
    }

    private JurisdictionTaxingRight getTaxingRight(List<JurisdictionSection> sections, List<Integer> indexes) {
        JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
        return section != null ? getAt(section.getTaxingRights(), getIndex(indexes, 1)) : null;
    }

    private LowTaxJurisdiction getLowTaxJurisdiction(List<JurisdictionSection> sections, List<Integer> indexes) {
        JurisdictionSection section = getAt(sections, getIndex(indexes, 0));
        return section != null ? section.getLowTaxJurisdiction() : null;
    }

    private LowTaxConstituentEntity getLowTaxConstituentEntity(
            List<JurisdictionSection> sections,
            List<Integer> indexes) {
        LowTaxJurisdiction lowTaxJurisdiction = getLowTaxJurisdiction(sections, indexes);
        return lowTaxJurisdiction != null
                ? getAt(lowTaxJurisdiction.getLowTaxConstituentEntities(), getIndex(indexes, 1))
                : null;
    }

    private IirAllocation getIirAllocation(List<JurisdictionSection> sections, List<Integer> indexes) {
        LowTaxConstituentEntity entity = getLowTaxConstituentEntity(sections, indexes);
        return entity != null ? getAt(entity.getIirAllocations(), getIndex(indexes, 2)) : null;
    }

    private UTPRAttribution getUtprAttribution(List<UTPRAttribution> attributions, List<Integer> indexes) {
        return getAt(attributions, getIndex(indexes, 0));
    }

    private boolean hasSafeHarbourValue(SafeHarbourAndExclusion safeHarbour) {
        return safeHarbour != null
                && (safeHarbour.getSelectedSafeHarbour() != null
                        || safeHarbour.getDeMinimisElection() != null
                        || safeHarbour.getTransitionalCbcrSafeHarbour() != null
                        || safeHarbour.getTransitionalUtprSafeHarbour() != null
                        || safeHarbour.getQdmttSafeHarbour() != null
                        || safeHarbour.getInitialPhaseOfInternationalActivity() != null);
    }

    private boolean hasEtrComputationValue(EtrComputation computation) {
        return computation != null
                && (computation.getFinancialAccountingNetIncomeOrLoss() != null
                        || computation.getGlobeIncomeOrLoss() != null
                        || computation.getAdjustedCoveredTaxes() != null
                        || computation.getEffectiveTaxRate() != null
                        || computation.getSubstanceBasedIncomeExclusion() != null
                        || computation.getAdditionalTopUpTax() != null);
    }

    private boolean hasTopUpTaxComputationValue(TopUpTaxComputation computation) {
        return computation != null
                && (computation.getQdmttTopUpTax() != null
                        || computation.getGlobeTopUpTax() != null
                        || computation.getDomesticTopUpTax() != null
                        || computation.getAllocatedTopUpTax() != null
                        || computation.getResidualTopUpTax() != null);
    }

    private <T> T getAt(List<T> values, int index) {
        if (values == null || index < 0 || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private <T> void removeAt(List<T> values, int index) {
        if (values != null && index >= 0 && index < values.size()) {
            values.remove(index);
        }
    }

    private List<Integer> getIndexedPositions(HttpServletRequest request, String collectionPath) {
        if (request == null || collectionPath == null) {
            return Collections.emptyList();
        }
        Set<Integer> positions = new LinkedHashSet<>();
        String start = collectionPath + "[";
        for (String parameterName : request.getParameterMap().keySet()) {
            if (!parameterName.startsWith(start)) {
                continue;
            }
            int closeIndex = parameterName.indexOf(']', start.length());
            if (closeIndex < 0) {
                continue;
            }
            try {
                positions.add(Integer.parseInt(parameterName.substring(start.length(), closeIndex)));
            } catch (NumberFormatException exception) {
                // Ignore malformed form field names.
            }
        }
        List<Integer> sortedPositions = new ArrayList<>(positions);
        Collections.sort(sortedPositions);
        return sortedPositions;
    }

    private String getActionName(String action) {
        String cleanAction = FormValueParser.clean(action);
        if (cleanAction == null) {
            return "";
        }
        int separatorIndex = cleanAction.indexOf(':');
        return separatorIndex >= 0 ? cleanAction.substring(0, separatorIndex) : cleanAction;
    }

    private List<Integer> getActionIndexes(String action) {
        String cleanAction = FormValueParser.clean(action);
        if (cleanAction == null) {
            return Collections.emptyList();
        }
        String[] parts = cleanAction.split(":");
        List<Integer> indexes = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            try {
                indexes.add(Integer.parseInt(parts[i]));
            } catch (NumberFormatException exception) {
                indexes.add(-1);
            }
        }
        return indexes;
    }

    private int getIndex(List<Integer> indexes, int position) {
        if (indexes == null || position < 0 || position >= indexes.size()) {
            return -1;
        }
        return indexes.get(position);
    }

    private void bindString(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            String... parameterNames) {
        bindString(request, result, setter, FormValueParser::clean, parameterNames);
    }

    private void bindString(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            Function<String, String> cleaner,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(cleaner.apply(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindStringWithFreeValue(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            Function<String, String> cleaner,
            String selectedParameterName,
            String freeParameterName,
            String... legacyParameterNames) {
        boolean hasSelectedParameter = hasParameter(request, selectedParameterName);
        boolean hasFreeParameter = hasParameter(request, freeParameterName);
        boolean hasLegacyParameter = hasParameter(request, legacyParameterNames);
        if (!hasSelectedParameter && !hasFreeParameter && !hasLegacyParameter) {
            return;
        }

        String freeValue = hasFreeParameter ? FormValueParser.clean(getParameter(request, freeParameterName)) : null;
        String rawValue = freeValue != null
                ? getParameter(request, freeParameterName)
                : getParameter(request, selectedParameterName);
        if (rawValue == null) {
            rawValue = getParameter(request, legacyParameterNames);
        }
        setter.accept(cleaner.apply(rawValue));
        result.markChanged();
    }

    private void bindLocalDate(
            HttpServletRequest request,
            BindingResult result,
            Consumer<LocalDate> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseLocalDate(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindLocalDateTime(
            HttpServletRequest request,
            BindingResult result,
            Consumer<LocalDateTime> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseLocalDateTime(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindBoolean(
            HttpServletRequest request,
            BindingResult result,
            Consumer<Boolean> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseBoolean(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindCountryCodeList(
            HttpServletRequest request,
            BindingResult result,
            Consumer<List<String>> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        List<String> values = FormValueParser.parseStringList(getParameterValues(request, parameterNames));
        setter.accept(toUpperCaseValues(values));
        result.markChanged();
    }

    private List<String> toUpperCaseValues(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            String cleanValue = FormValueParser.clean(value);
            if (cleanValue != null) {
                result.add(cleanValue.toUpperCase(Locale.ROOT));
            }
        }
        return result;
    }

    private void applyFrenchTinDefaultsIfApplicable(Tin tin, boolean preferFrenchDefaults) {
        if (tin == null || !FormValueParser.hasText(tin.getValue())) {
            return;
        }
        if (frenchIdentifierService.isNoTinValue(tin.getValue())) {
            frenchIdentifierService.applyNoTinDefaults(tin);
            return;
        }
        if (preferFrenchDefaults
                || frenchIdentifierService.isFrance(tin.getIssuedBy())
                || frenchIdentifierService.isFrenchTinType(tin.getTypeOfTin())
                || frenchIdentifierService.looksLikeIdsp(tin.getValue())) {
            frenchIdentifierService.applyFrenchTinDefaults(tin);
        }
    }

    private boolean containsFrance(List<String> countryCodes) {
        if (countryCodes == null) {
            return false;
        }
        for (String countryCode : countryCodes) {
            if (frenchIdentifierService.isFrance(countryCode)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasParameter(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return false;
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                return true;
            }
        }
        return false;
    }

    private String getParameter(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return null;
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                return request.getParameter(parameterName);
            }
        }
        return null;
    }

    private String[] getParameterValues(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return new String[0];
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                String[] values = request.getParameterValues(parameterName);
                return values != null ? values : new String[0];
            }
        }
        return new String[0];
    }
}
