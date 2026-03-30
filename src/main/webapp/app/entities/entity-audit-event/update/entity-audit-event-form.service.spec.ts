import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../entity-audit-event.test-samples';

import { EntityAuditEventFormService } from './entity-audit-event-form.service';

describe('EntityAuditEvent Form Service', () => {
  let service: EntityAuditEventFormService;

  beforeEach(() => {
    service = TestBed.inject(EntityAuditEventFormService);
  });

  describe('Service methods', () => {
    describe('createEntityAuditEventFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createEntityAuditEventFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            entityId: expect.any(Object),
            entityType: expect.any(Object),
            action: expect.any(Object),
            entityValue: expect.any(Object),
            commitVersion: expect.any(Object),
            modifiedBy: expect.any(Object),
            modifiedDate: expect.any(Object),
          }),
        );
      });

      it('passing IEntityAuditEvent should create a new form with FormGroup', () => {
        const formGroup = service.createEntityAuditEventFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            entityId: expect.any(Object),
            entityType: expect.any(Object),
            action: expect.any(Object),
            entityValue: expect.any(Object),
            commitVersion: expect.any(Object),
            modifiedBy: expect.any(Object),
            modifiedDate: expect.any(Object),
          }),
        );
      });
    });

    describe('getEntityAuditEvent', () => {
      it('should return NewEntityAuditEvent for default EntityAuditEvent initial value', () => {
        const formGroup = service.createEntityAuditEventFormGroup(sampleWithNewData);

        const entityAuditEvent = service.getEntityAuditEvent(formGroup);

        expect(entityAuditEvent).toMatchObject(sampleWithNewData);
      });

      it('should return NewEntityAuditEvent for empty EntityAuditEvent initial value', () => {
        const formGroup = service.createEntityAuditEventFormGroup();

        const entityAuditEvent = service.getEntityAuditEvent(formGroup);

        expect(entityAuditEvent).toMatchObject({});
      });

      it('should return IEntityAuditEvent', () => {
        const formGroup = service.createEntityAuditEventFormGroup(sampleWithRequiredData);

        const entityAuditEvent = service.getEntityAuditEvent(formGroup);

        expect(entityAuditEvent).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IEntityAuditEvent should not enable id FormControl', () => {
        const formGroup = service.createEntityAuditEventFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewEntityAuditEvent should disable id FormControl', () => {
        const formGroup = service.createEntityAuditEventFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
