package fr.openglobexml.service;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.service.draft.GlobeReturnDraftService;
import fr.openglobexml.service.form.FormModelService;
import fr.openglobexml.service.message.MessageSpecDefaultsService;
import fr.openglobexml.service.reference.ReferenceDataService;
import fr.openglobexml.service.validation.GlobeReturnValidationService;
import fr.openglobexml.service.validation.ValidationResult;
import fr.openglobexml.service.workflow.GlobeWorkflowService;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;

import java.util.Map;

/**
 * Facade applicative simple pour les futurs servlets de workflow.
 */
public class GlobeApplicationService {

    private final GlobeReturnDraftService draftService;
    private final GlobeWorkflowService workflowService;
    private final GlobeReturnValidationService validationService;
    private final ReferenceDataService referenceDataService;
    private final MessageSpecDefaultsService messageSpecDefaultsService;
    private final FormModelService formModelService;

    public GlobeApplicationService() {
        this.draftService = new GlobeReturnDraftService();
        this.workflowService = new GlobeWorkflowService(draftService);
        this.validationService = new GlobeReturnValidationService();
        this.referenceDataService = new ReferenceDataService();
        this.messageSpecDefaultsService = new MessageSpecDefaultsService();
        this.formModelService = new FormModelService(
                workflowService,
                validationService,
                referenceDataService,
                messageSpecDefaultsService);
    }

    public GlobeReturn createNewDraft() {
        return draftService.createNewDraft();
    }

    public Map<String, Object> buildFormModel(GlobeReturn draft, GlobeWorkflowStep step) {
        GlobeReturn currentDraft = draftService.ensureDraft(draft);
        GlobeWorkflowStep currentStep = step != null ? step : workflowService.getFirstStep();
        if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC) {
            initializeMessageSpecDefaults(currentDraft);
        }

        return switch (currentStep) {
            case WELCOME -> formModelService.buildWelcomeModel(currentDraft);
            case MESSAGE_SPEC -> formModelService.buildMessageSpecModel(currentDraft);
            case FILING_INFO -> formModelService.buildFilingInfoModel(currentDraft);
            case GENERAL_SECTION -> formModelService.buildGeneralSectionModel(currentDraft);
            case SUMMARY -> formModelService.buildSummaryModel(currentDraft);
            case JURISDICTION_SECTION -> formModelService.buildJurisdictionSectionModel(currentDraft);
            case UTPR_ATTRIBUTION -> formModelService.buildUtprAttributionModel(currentDraft);
            case REVIEW -> formModelService.buildReviewModel(currentDraft);
            case EXPORT -> buildExportLikeModel(currentDraft);
        };
    }

    public ValidationResult validate(GlobeReturn draft) {
        return validationService.validateDraft(draft);
    }

    public GlobeWorkflowStep resolveStep(String stepCode) {
        return workflowService.resolveStep(stepCode);
    }

    private Map<String, Object> buildExportLikeModel(GlobeReturn draft) {
        Map<String, Object> model = formModelService.buildReviewModel(draft);
        GlobeWorkflowStep exportStep = GlobeWorkflowStep.EXPORT;
        model.put("currentStep", exportStep);
        model.put("currentJspPath", exportStep.getJspPath());
        model.put("canExport", workflowService.canAccessStep(draft, exportStep));
        return model;
    }

    private void initializeMessageSpecDefaults(GlobeReturn draft) {
        if (draft == null) {
            return;
        }
        MessageSpec messageSpec = draft.getMessageSpec();
        if (messageSpec == null) {
            messageSpec = new MessageSpec();
            draft.setMessageSpec(messageSpec);
        }
        if (messageSpecDefaultsService.isEmpty(messageSpec)) {
            messageSpecDefaultsService.applyFrenchFilingDefaults(messageSpec);
        }
    }
}
