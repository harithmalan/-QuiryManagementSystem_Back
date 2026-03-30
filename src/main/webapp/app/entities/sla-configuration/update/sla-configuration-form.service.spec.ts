import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../sla-configuration.test-samples';

import { SlaConfigurationFormService } from './sla-configuration-form.service';

describe('SlaConfiguration Form Service', () => {
  let service: SlaConfigurationFormService;

  beforeEach(() => {
    service = TestBed.inject(SlaConfigurationFormService);
  });

  describe('Service methods', () => {
    describe('createSlaConfigurationFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSlaConfigurationFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            priority: expect.any(Object),
            responseHours: expect.any(Object),
            resolutionHours: expect.any(Object),
            isActive: expect.any(Object),
          }),
        );
      });

      it('passing ISlaConfiguration should create a new form with FormGroup', () => {
        const formGroup = service.createSlaConfigurationFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            priority: expect.any(Object),
            responseHours: expect.any(Object),
            resolutionHours: expect.any(Object),
            isActive: expect.any(Object),
          }),
        );
      });
    });

    describe('getSlaConfiguration', () => {
      it('should return NewSlaConfiguration for default SlaConfiguration initial value', () => {
        const formGroup = service.createSlaConfigurationFormGroup(sampleWithNewData);

        const slaConfiguration = service.getSlaConfiguration(formGroup);

        expect(slaConfiguration).toMatchObject(sampleWithNewData);
      });

      it('should return NewSlaConfiguration for empty SlaConfiguration initial value', () => {
        const formGroup = service.createSlaConfigurationFormGroup();

        const slaConfiguration = service.getSlaConfiguration(formGroup);

        expect(slaConfiguration).toMatchObject({});
      });

      it('should return ISlaConfiguration', () => {
        const formGroup = service.createSlaConfigurationFormGroup(sampleWithRequiredData);

        const slaConfiguration = service.getSlaConfiguration(formGroup);

        expect(slaConfiguration).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISlaConfiguration should not enable id FormControl', () => {
        const formGroup = service.createSlaConfigurationFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSlaConfiguration should disable id FormControl', () => {
        const formGroup = service.createSlaConfigurationFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
