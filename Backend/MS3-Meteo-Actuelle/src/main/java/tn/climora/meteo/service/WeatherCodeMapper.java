
package tn.climora.meteo.service;

import tn.climora.meteo.enums.ConditionMeteo;

public class WeatherCodeMapper {

    private WeatherCodeMapper() {
    }

    public static ConditionMeteo toCondition(Integer code) {

        if (code == null) {
            return ConditionMeteo.INCONNU;
        }

        switch (code) {

            // Clear sky
            case 0:
                return ConditionMeteo.ENSOLEILLE;

            // Mainly clear, partly cloudy, overcast
            case 1:
            case 2:
            case 3:
                return ConditionMeteo.NUAGEUX;

            // Fog
            case 45:
            case 48:
                return ConditionMeteo.BROUILLARD;

            // Drizzle and rain
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
            case 80:
            case 81:
            case 82:
                return ConditionMeteo.PLUVIEUX;

            // Snow
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                return ConditionMeteo.NEIGEUX;

            // Thunderstorms
            case 95:
            case 96:
            case 99:
                return ConditionMeteo.ORAGEUX;

            default:
                return ConditionMeteo.INCONNU;
        }
    }
}
