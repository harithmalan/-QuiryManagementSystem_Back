package com.geoedge.ims.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class EntityAuditEventCriteriaTest {

    @Test
    void newEntityAuditEventCriteriaHasAllFiltersNullTest() {
        var entityAuditEventCriteria = new EntityAuditEventCriteria();
        assertThat(entityAuditEventCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void entityAuditEventCriteriaFluentMethodsCreatesFiltersTest() {
        var entityAuditEventCriteria = new EntityAuditEventCriteria();

        setAllFilters(entityAuditEventCriteria);

        assertThat(entityAuditEventCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void entityAuditEventCriteriaCopyCreatesNullFilterTest() {
        var entityAuditEventCriteria = new EntityAuditEventCriteria();
        var copy = entityAuditEventCriteria.copy();

        assertThat(entityAuditEventCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(entityAuditEventCriteria)
        );
    }

    @Test
    void entityAuditEventCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var entityAuditEventCriteria = new EntityAuditEventCriteria();
        setAllFilters(entityAuditEventCriteria);

        var copy = entityAuditEventCriteria.copy();

        assertThat(entityAuditEventCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(entityAuditEventCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var entityAuditEventCriteria = new EntityAuditEventCriteria();

        assertThat(entityAuditEventCriteria).hasToString("EntityAuditEventCriteria{}");
    }

    private static void setAllFilters(EntityAuditEventCriteria entityAuditEventCriteria) {
        entityAuditEventCriteria.id();
        entityAuditEventCriteria.entityId();
        entityAuditEventCriteria.entityType();
        entityAuditEventCriteria.action();
        entityAuditEventCriteria.commitVersion();
        entityAuditEventCriteria.modifiedBy();
        entityAuditEventCriteria.modifiedDate();
        entityAuditEventCriteria.distinct();
    }

    private static Condition<EntityAuditEventCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getEntityId()) &&
                condition.apply(criteria.getEntityType()) &&
                condition.apply(criteria.getAction()) &&
                condition.apply(criteria.getCommitVersion()) &&
                condition.apply(criteria.getModifiedBy()) &&
                condition.apply(criteria.getModifiedDate()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<EntityAuditEventCriteria> copyFiltersAre(
        EntityAuditEventCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getEntityId(), copy.getEntityId()) &&
                condition.apply(criteria.getEntityType(), copy.getEntityType()) &&
                condition.apply(criteria.getAction(), copy.getAction()) &&
                condition.apply(criteria.getCommitVersion(), copy.getCommitVersion()) &&
                condition.apply(criteria.getModifiedBy(), copy.getModifiedBy()) &&
                condition.apply(criteria.getModifiedDate(), copy.getModifiedDate()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
