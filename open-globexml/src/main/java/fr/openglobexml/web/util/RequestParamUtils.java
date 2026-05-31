package fr.openglobexml.web.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Lecture defensive des parametres HTTP utilises par les servlets.
 */
public final class RequestParamUtils {

    private static final String ACTION_PARAMETER = "action";

    private RequestParamUtils() {
    }

    public static String getString(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    public static String getStringOrDefault(HttpServletRequest request, String name, String defaultValue) {
        String value = getString(request, name);
        return value != null ? value : defaultValue;
    }

    public static boolean isAction(HttpServletRequest request, String expectedAction) {
        String action = getAction(request);
        return action != null && action.equals(expectedAction);
    }

    public static String getAction(HttpServletRequest request) {
        String[] values = request.getParameterValues(ACTION_PARAMETER);
        if (values == null || values.length == 0) {
            return null;
        }
        for (int i = values.length - 1; i >= 0; i--) {
            String value = values[i];
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
