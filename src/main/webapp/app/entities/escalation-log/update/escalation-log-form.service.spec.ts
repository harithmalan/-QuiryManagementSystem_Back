import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../escalation-log.test-samples';

import { EscalationLogFormService } from './escalation-log-form.service';

describe('EscalationLog Form Service', () => {
  let service: EscalationLogFormService;

  beforeEach(() => {
    service = TestBed.inject(EscalationLogFormService);
  });

  describe('Service methods', () => {
    describe('createEscalationLogFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createEscalationLogFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            fromLevel: expect.any(Object),
            toLevel: expect.any(Object),
            reason: expect.any(Object),
            details: expect.any(Object),
            escalatedAt: expect.any(Object),
            escalatedBy: expect.any(Object),
            assignedTo: expect.any(Object),
            ticket: expect.any(Object),
          }),
        );
      });

      it('passing IEscalationLog should create a new form with FormGroup', () => {
        const formGroup = service.createEscalationLogFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            fromLevel: expect.any(Object),
            toLevel: expect.any(Object),
            reason: expect.any(Object),
            details: expect.any(Object),
            escalatedAt: expect.any(Object),
            escalatedBy: expect.any(Object),
            assignedTo: expect.any(Object),
            ticket: expect.any(Object),
          }),
        );
      });
    });

    describe('getEscalationLog', () => {
      it('should return NewEscalationLog for default EscalationLog initial value', () => {
        const formGroup = service.createEscalationLogFormGroup(sampleWithNewData);

        const escalationLog = service.getEscalationLog(formGroup);

        expect(escalationLog).toMatchObject(sampleWithNewData);
      });

      it('should return NewEscalationLog for empty EscalationLog initial value', () => {
        const formGroup = service.createEscalationLogFormGroup();

        const escalationLog = service.getEscalationLog(formGroup);

        expect(escalationLog).toMatchObject({});
      });

      it('should return IEscalationLog', () => {
        const formGroup = service.createEscalationLogFormGroup(sampleWithRequiredData);

        const escalationLog = service.getEscalationLog(formGroup);

        expect(escalationLog).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IEscalationLog should not enable id FormControl', () => {
        const formGroup = service.createEscalationLogFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewEscalationLog should disable id FormControl', () => {
        const formGroup = service.createEscalationLogFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
