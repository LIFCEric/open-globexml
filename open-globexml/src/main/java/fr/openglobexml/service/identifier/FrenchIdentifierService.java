package fr.openglobexml.service.identifier;

import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.Tin;

import java.util.Locale;

/**
 * Centralise les regles applicatives de saisie des identifiants fiscaux francais.
 */
public class FrenchIdentifierService {

    public static final String FRANCE_COUNTRY_CODE = "FR";
    public static final String FRENCH_TIN_TYPE = "GIR3001";
    public static final String NO_TIN_TYPE = "GIR3004";
    public static final String NOTIN_VALUE = "NOTIN";

    public String normalizeSirenOrIdsp(String value) {
        String cleanValue = clean(value);
        if (cleanValue == null) {
            return null;
        }

        String upperValue = cleanValue.toUpperCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < upperValue.length(); i++) {
            char character = upperValue.charAt(i);
            if ((character >= 'A' && character <= 'Z') || (character >= '0' && character <= '9')) {
                builder.append(character);
            }
        }

        String normalizedValue = builder.toString();
        return normalizedValue.isBlank() ? null : normalizedValue;
    }

    public boolean looksLikeSiren(String value) {
        String normalizedValue = normalizeSirenOrIdsp(value);
        return normalizedValue != null && normalizedValue.matches("[0-9]{9}");
    }

    public boolean looksLikeIdsp(String value) {
        String normalizedValue = normalizeSirenOrIdsp(value);
        return normalizedValue != null && normalizedValue.matches("IDSP[A-Z0-9]+");
    }

    public boolean looksLikeFrenchIdentifier(String value) {
        return looksLikeSiren(value) || looksLikeIdsp(value);
    }

    public boolean isUsableForFrenchTinGIR3001(String value) {
        return looksLikeFrenchIdentifier(value);
    }

    public void applyFrenchTinDefaults(Tin tin) {
        if (tin == null) {
            return;
        }

        String normalizedValue = normalizeSirenOrIdsp(tin.getValue());
        if (normalizedValue == null) {
            return;
        }

        tin.setValue(normalizedValue);
        if (isNoTinValue(normalizedValue)) {
            applyNoTinDefaults(tin);
            return;
        }

        tin.setIssuedBy(FRANCE_COUNTRY_CODE);
        tin.setTypeOfTin(FRENCH_TIN_TYPE);
        tin.setUnknown(Boolean.FALSE);
    }

    public void applyNoTinDefaults(Tin tin) {
        if (tin == null) {
            return;
        }
        tin.setValue(NOTIN_VALUE);
        tin.setIssuedBy(null);
        tin.setTypeOfTin(NO_TIN_TYPE);
        tin.setUnknown(Boolean.TRUE);
    }

    public String resolveDeclarantSirenOrIdsp(FilingInfo filingInfo) {
        FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
        return normalizeSirenOrIdsp(filingEntity != null ? filingEntity.getTin() : null);
    }

    public boolean isFrance(String value) {
        return FRANCE_COUNTRY_CODE.equalsIgnoreCase(clean(value));
    }

    public boolean isFrenchTinType(String value) {
        return FRENCH_TIN_TYPE.equalsIgnoreCase(clean(value));
    }

    public boolean isNoTinType(String value) {
        return NO_TIN_TYPE.equalsIgnoreCase(clean(value));
    }

    public boolean isNoTinValue(String value) {
        return NOTIN_VALUE.equalsIgnoreCase(normalizeSirenOrIdsp(value));
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}
