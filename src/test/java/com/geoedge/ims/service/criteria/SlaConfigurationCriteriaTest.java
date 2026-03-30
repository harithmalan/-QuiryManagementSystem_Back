package com.geoedge.ims.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class SlaConfigurationCriteriaTest {

    @Test
    void newSlaConfigurationCriteriaHasAllFiltersNullTest() {
        var slaConfigurationCriteria = new SlaConfigurationCriteria();
        assertThat(slaConfigurationCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void slaConfigurationCriteriaFluentMethodsCreatesFiltersTest() {
        var slaConfigurationCriteria = new SlaConfigurationCriteria();

        setAllFilters(slaConfigurationCriteria);

        assertThat(slaConfigurationCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void slaConfigurationCriteriaCopyCreatesNullFilterTest() {
        var slaConfigurationCriteria = new SlaConfigurationCriteria();
        var copy = slaConfigurationCriteria.copy();

        assertThat(slaConfigurationCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(slaConfigurationCriteria)
        );
    }

    @Test
    void slaConfigurationCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var slaConfigurationCriteria = new SlaConfigurationCriteria();
        setAllFilters(slaConfigurationCriteria);

        var copy = slaConfigurationCriteria.copy();

        assertThat(slaConfigurationCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(slaConfigurationCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var slaConfigurationCriteria = new SlaConfigurationCriteria();

        assertThat(slaConfigurationCriteria).hasToString("SlaConfigurationCriteria{}");
    }

    private static void setAllFilters(SlaConfigurationCriteria slaConfigurationCriteria) {
        slaConfigurationCriteria.id();
        slaConfigurationCriteria.priority();
        slaConfigurationCriteria.responseHours();
        slaConfigurationCriteria.resolutionHours();
        slaConfigurationCriteria.isActive();
        slaConfigurationCriteria.distinct();
    }

    private static Condition<SlaConfigurationCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getPriority()) &&
                condition.apply(criteria.getResponseHours()) &&
                condition.apply(criteria.getResolutionHours()) &&
                condition.apply(criteria.getIsActive()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<SlaConfigurationCriteria> copyFiltersAre(
        SlaConfigurationCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getPriority(), copy.getPriority()) &&
                condition.apply(criteria.getResponseHours(), copy.getResponseHours()) &&
                condition.apply(criteria.getResolutionHours(), copy.getResolutionHours()) &&
                condition.apply(criteria.getIsActive(), copy.getIsActive()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
