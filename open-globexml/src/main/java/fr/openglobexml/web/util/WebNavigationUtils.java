package fr.openglobexml.web.util;

import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Regroupe les chemins de navigation de l'espace applicatif.
 */
public final class WebNavigationUtils {

    public static final String APP_PATH = "/app";
    public static final String APP_JSP_PATH = "/WEB-INF/views/app.jsp";
    public static final String STEP_PARAMETER = "step";

    private WebNavigationUtils() {
    }

    public static String appUrl(HttpServletRequest request) {
        return contextPath(request) + APP_PATH;
    }

    public static String appUrl(HttpServletRequest request, GlobeWorkflowStep step) {
        return appUrl(request) + "?" + STEP_PARAMETER + "=" + safeStepCode(step != null ? step.getCode() : null);
    }

    public static String redirectToStep(HttpServletRequest request, GlobeWorkflowStep step) {
        return appUrl(request, step);
    }

    public static String safeStepCode(String rawStepCode) {
        if (rawStepCode == null || rawStepCode.isBlank()) {
            return defaultStepCode();
        }

        String trimmedValue = rawStepCode.trim().toLowerCase();
        StringBuilder safeValue = new StringBuilder(trimmedValue.length());
        for (int i = 0; i < trimmedValue.length(); i++) {
            char currentChar = trimmedValue.charAt(i);
            if ((currentChar >= 'a' && currentChar <= 'z')
                    || (currentChar >= '0' && currentChar <= '9')
                    || currentChar == '-'
                    || currentChar == '_') {
                safeValue.append(currentChar);
            }
        }

        return safeValue.length() > 0 ? safeValue.toString() : defaultStepCode();
    }

    public static String defaultStepCode() {
        return GlobeWorkflowStep.WELCOME.getCode();
    }

    private static String contextPath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return contextPath != null ? contextPath : "";
    }
}
