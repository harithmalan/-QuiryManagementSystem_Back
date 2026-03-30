import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ISlaConfiguration, NewSlaConfiguration } from '../sla-configuration.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISlaConfiguration for edit and NewSlaConfigurationFormGroupInput for create.
 */
type SlaConfigurationFormGroupInput = ISlaConfiguration | PartialWithRequiredKeyOf<NewSlaConfiguration>;

type SlaConfigurationFormDefaults = Pick<NewSlaConfiguration, 'id' | 'isActive'>;

type SlaConfigurationFormGroupContent = {
  id: FormControl<ISlaConfiguration['id'] | NewSlaConfiguration['id']>;
  priority: FormControl<ISlaConfiguration['priority']>;
  responseHours: FormControl<ISlaConfiguration['responseHours']>;
  resolutionHours: FormControl<ISlaConfiguration['resolutionHours']>;
  isActive: FormControl<ISlaConfiguration['isActive']>;
};

export type SlaConfigurationFormGroup = FormGroup<SlaConfigurationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SlaConfigurationFormService {
  createSlaConfigurationFormGroup(slaConfiguration?: SlaConfigurationFormGroupInput): SlaConfigurationFormGroup {
    const slaConfigurationRawValue = {
      ...this.getFormDefaults(),
      ...(slaConfiguration ?? { id: null }),
    };
    return new FormGroup<SlaConfigurationFormGroupContent>({
      id: new FormControl(
        { value: slaConfigurationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      priority: new FormControl(slaConfigurationRawValue.priority, {
        validators: [Validators.required],
      }),
      responseHours: new FormControl(slaConfigurationRawValue.responseHours, {
        validators: [Validators.required, Validators.min(1)],
      }),
      resolutionHours: new FormControl(slaConfigurationRawValue.resolutionHours, {
        validators: [Validators.required, Validators.min(1)],
      }),
      isActive: new FormControl(slaConfigurationRawValue.isActive, {
        validators: [Validators.required],
      }),
    });
  }

  getSlaConfiguration(form: SlaConfigurationFormGroup): ISlaConfiguration | NewSlaConfiguration {
    return form.getRawValue() as ISlaConfiguration | NewSlaConfiguration;
  }

  resetForm(form: SlaConfigurationFormGroup, slaConfiguration: SlaConfigurationFormGroupInput): void {
    const slaConfigurationRawValue = { ...this.getFormDefaults(), ...slaConfiguration };
    form.reset({
      ...slaConfigurationRawValue,
      id: { value: slaConfigurationRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): SlaConfigurationFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
