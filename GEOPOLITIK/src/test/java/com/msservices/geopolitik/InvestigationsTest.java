package com.msservices.geopolitik;

import com.msservices.geopolitik.connection.queries.improvementQueries.Improvement;
import com.msservices.geopolitik.functions.improvementsFunctions.countryInvestigations;
import com.msservices.geopolitik.functions.improvementsFunctions.investigations;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvestigationsTest {

    private static Improvement improvement(int id) {
        return new Improvement(id, "Improvement " + id, null, 10.0, "Civil", "", 0);
    }

    @Test
    void addImprovementRejectsNullAndDuplicates() {
        investigations inv = new investigations();
        assertFalse(inv.addImprovement(null));
        assertTrue(inv.addImprovement(improvement(2)));
        assertFalse(inv.addImprovement(improvement(2)));
        assertEquals(1, inv.getImprovements().size());
    }

    @Test
    void getImprovementsReturnsSortedById() {
        investigations inv = new investigations();
        inv.addImprovement(improvement(3));
        inv.addImprovement(improvement(1));
        inv.addImprovement(improvement(2));
        List<Integer> ids = inv.getImprovements().stream()
                .map(Improvement::idImprovement).toList();
        assertEquals(List.of(1, 2, 3), ids);
    }

    @Test
    void countryInvestigationsKeepsCountriesSeparate() {
        // Distinct ids: countryInvestigations is a process-wide singleton.
        countryInvestigations all = countryInvestigations.getInstance();
        all.addImprovement(991, improvement(1));
        all.addImprovement(992, improvement(2));
        assertEquals(List.of(1), all.getInvestigations(991).getImprovements()
                .stream().map(Improvement::idImprovement).toList());
        assertEquals(List.of(2), all.getInvestigations(992).getImprovements()
                .stream().map(Improvement::idImprovement).toList());
        all.removeInvestigations(991);
        all.removeInvestigations(992);
    }
}
