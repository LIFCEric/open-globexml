package fr.openglobexml.service.workflow;

import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.service.draft.GlobeReturnDraftService;

import java.util.List;

/**
 * Pilote les etapes accessibles dans le workflow de saisie.
 */
public class GlobeWorkflowService {

    private final GlobeReturnDraftService draftService;

    public GlobeWorkflowService() {
        this(new GlobeReturnDraftService());
    }

    public GlobeWorkflowService(GlobeReturnDraftService draftService) {
        this.draftService = draftService;
    }

    public List<GlobeWorkflowStep> getSteps() {
        return List.of(GlobeWorkflowStep.values());
    }

    public GlobeWorkflowStep getFirstStep() {
        return GlobeWorkflowStep.WELCOME;
    }

    public GlobeWorkflowStep getNextStep(GlobeWorkflowStep currentStep) {
        if (currentStep == null) {
            return getFirstStep();
        }
        GlobeWorkflowStep[] values = GlobeWorkflowStep.values();
        int nextOrdinal = currentStep.ordinal() + 1;
        return nextOrdinal < values.length ? values[nextOrdinal] : currentStep;
    }

    public GlobeWorkflowStep getPreviousStep(GlobeWorkflowStep currentStep) {
        if (currentStep == null) {
            return getFirstStep();
        }
        int previousOrdinal = currentStep.ordinal() - 1;
        return previousOrdinal >= 0 ? GlobeWorkflowStep.values()[previousOrdinal] : currentStep;
    }

    public boolean canAccessStep(GlobeReturn draft, GlobeWorkflowStep step) {
        if (step == null) {
            return false;
        }
        return switch (step) {
            case WELCOME, MESSAGE_SPEC, FILING_INFO, GENERAL_SECTION -> true;
            case SUMMARY -> draftService.isReadyForSummary(draft);
            case JURISDICTION_SECTION, UTPR_ATTRIBUTION -> draftService.isReadyForJurisdictionSections(draft);
            case REVIEW -> draftService.isReadyForSummary(draft);
            case EXPORT -> draftService.isReadyForExport(draft);
        };
    }

    public int getCompletionPercentage(GlobeReturn draft) {
        if (draft == null) {
            return 0;
        }

        int total = GlobeWorkflowStep.values().length;
        int completed = 0;

        if (draftService.isDraftStarted(draft)) {
            completed++;
        }
        if (draft.getMessageSpec() != null && draft.getMessageSpec().isComplete()) {
            completed++;
        }
        if (draft.getFilingInfo() != null && draft.getFilingInfo().isComplete()) {
            completed++;
        }
        if (draft.getGeneralSection() != null && draft.getGeneralSection().isComplete()) {
            completed++;
        }
        if (hasCompleteSummaries(draft)) {
            completed++;
        }
        if (hasCompleteJurisdictionSections(draft)) {
            completed++;
        }
        if (hasCompleteUtprAttributions(draft)) {
            completed++;
        }
        if (draftService.isReadyForExport(draft)) {
            completed += 2;
        }

        return Math.min(100, Math.round((completed * 100.0f) / total));
    }

    public GlobeWorkflowStep resolveStep(String stepCode) {
        if (stepCode == null || stepCode.isBlank()) {
            return getFirstStep();
        }
        for (GlobeWorkflowStep step : GlobeWorkflowStep.values()) {
            if (step.getCode().equalsIgnoreCase(stepCode) || step.name().equalsIgnoreCase(stepCode)) {
                return step;
            }
        }
        return getFirstStep();
    }

    private boolean hasCompleteSummaries(GlobeReturn draft) {
        return draft.getSummaries() != null
                && !draft.getSummaries().isEmpty()
                && draft.getSummaries().stream().allMatch(summary -> summary != null && summary.isComplete());
    }

    private boolean hasCompleteJurisdictionSections(GlobeReturn draft) {
        return draft.getJurisdictionSections() != null
                && !draft.getJurisdictionSections().isEmpty()
                && draft.getJurisdictionSections().stream()
                        .allMatch(section -> section != null && section.isComplete());
    }

    private boolean hasCompleteUtprAttributions(GlobeReturn draft) {
        if (draft.getUtprAttributions() == null || draft.getUtprAttributions().isEmpty()) {
            return true;
        }
        return draft.getUtprAttributions().stream()
                .filter(attribution -> attribution != null && attribution.hasAttributionLines())
                .allMatch(attribution -> attribution != null && attribution.isComplete());
    }
}
