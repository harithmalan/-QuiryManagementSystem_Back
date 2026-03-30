package com.geoedge.ims.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TicketCommentCriteriaTest {

    @Test
    void newTicketCommentCriteriaHasAllFiltersNullTest() {
        var ticketCommentCriteria = new TicketCommentCriteria();
        assertThat(ticketCommentCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void ticketCommentCriteriaFluentMethodsCreatesFiltersTest() {
        var ticketCommentCriteria = new TicketCommentCriteria();

        setAllFilters(ticketCommentCriteria);

        assertThat(ticketCommentCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void ticketCommentCriteriaCopyCreatesNullFilterTest() {
        var ticketCommentCriteria = new TicketCommentCriteria();
        var copy = ticketCommentCriteria.copy();

        assertThat(ticketCommentCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(ticketCommentCriteria)
        );
    }

    @Test
    void ticketCommentCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var ticketCommentCriteria = new TicketCommentCriteria();
        setAllFilters(ticketCommentCriteria);

        var copy = ticketCommentCriteria.copy();

        assertThat(ticketCommentCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(ticketCommentCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var ticketCommentCriteria = new TicketCommentCriteria();

        assertThat(ticketCommentCriteria).hasToString("TicketCommentCriteria{}");
    }

    private static void setAllFilters(TicketCommentCriteria ticketCommentCriteria) {
        ticketCommentCriteria.id();
        ticketCommentCriteria.isInternal();
        ticketCommentCriteria.authorId();
        ticketCommentCriteria.ticketId();
        ticketCommentCriteria.distinct();
    }

    private static Condition<TicketCommentCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getIsInternal()) &&
                condition.apply(criteria.getAuthorId()) &&
                condition.apply(criteria.getTicketId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TicketCommentCriteria> copyFiltersAre(
        TicketCommentCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getIsInternal(), copy.getIsInternal()) &&
                condition.apply(criteria.getAuthorId(), copy.getAuthorId()) &&
                condition.apply(criteria.getTicketId(), copy.getTicketId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
