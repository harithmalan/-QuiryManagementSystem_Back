package com.geoedge.ims.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class EscalationLogCriteriaTest {

    @Test
    void newEscalationLogCriteriaHasAllFiltersNullTest() {
        var escalationLogCriteria = new EscalationLogCriteria();
        assertThat(escalationLogCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void escalationLogCriteriaFluentMethodsCreatesFiltersTest() {
        var escalationLogCriteria = new EscalationLogCriteria();

        setAllFilters(escalationLogCriteria);

        assertThat(escalationLogCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void escalationLogCriteriaCopyCreatesNullFilterTest() {
        var escalationLogCriteria = new EscalationLogCriteria();
        var copy = escalationLogCriteria.copy();

        assertThat(escalationLogCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(escalationLogCriteria)
        );
    }

    @Test
    void escalationLogCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var escalationLogCriteria = new EscalationLogCriteria();
        setAllFilters(escalationLogCriteria);

        var copy = escalationLogCriteria.copy();

        assertThat(escalationLogCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(escalationLogCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var escalationLogCriteria = new EscalationLogCriteria();

        assertThat(escalationLogCriteria).hasToString("EscalationLogCriteria{}");
    }

    private static void setAllFilters(EscalationLogCriteria escalationLogCriteria) {
        escalationLogCriteria.id();
        escalationLogCriteria.fromLevel();
        escalationLogCriteria.toLevel();
        escalationLogCriteria.reason();
        escalationLogCriteria.escalatedAt();
        escalationLogCriteria.escalatedById();
        escalationLogCriteria.assignedToId();
        escalationLogCriteria.ticketId();
        escalationLogCriteria.distinct();
    }

    private static Condition<EscalationLogCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFromLevel()) &&
                condition.apply(criteria.getToLevel()) &&
                condition.apply(criteria.getReason()) &&
                condition.apply(criteria.getEscalatedAt()) &&
                condition.apply(criteria.getEscalatedById()) &&
                condition.apply(criteria.getAssignedToId()) &&
                condition.apply(criteria.getTicketId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<EscalationLogCriteria> copyFiltersAre(
        EscalationLogCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFromLevel(), copy.getFromLevel()) &&
                condition.apply(criteria.getToLevel(), copy.getToLevel()) &&
                condition.apply(criteria.getReason(), copy.getReason()) &&
                condition.apply(criteria.getEscalatedAt(), copy.getEscalatedAt()) &&
                condition.apply(criteria.getEscalatedById(), copy.getEscalatedById()) &&
                condition.apply(criteria.getAssignedToId(), copy.getAssignedToId()) &&
                condition.apply(criteria.getTicketId(), copy.getTicketId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
