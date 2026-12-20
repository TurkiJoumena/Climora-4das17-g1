package com.climora.previsions.client;

import com.climora.previsions.domain.enums.ConditionPrevue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MeteoApiClientTest {

    @Test
    void codesWmoConvertisEnConditions() {
        assertEquals(ConditionPrevue.ENSOLEILLE, MeteoApiClient.versCondition(0));
        assertEquals(ConditionPrevue.NUAGEUX, MeteoApiClient.versCondition(3));
        assertEquals(ConditionPrevue.PLUIE, MeteoApiClient.versCondition(61));
        assertEquals(ConditionPrevue.PLUIE, MeteoApiClient.versCondition(80));
        assertEquals(ConditionPrevue.ORAGE, MeteoApiClient.versCondition(95));
        assertEquals(ConditionPrevue.NUAGEUX, MeteoApiClient.versCondition(null));
    }
}
