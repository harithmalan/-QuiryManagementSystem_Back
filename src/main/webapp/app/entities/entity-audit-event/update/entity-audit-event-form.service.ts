import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IEntityAuditEvent, NewEntityAuditEvent } from '../entity-audit-event.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEntityAuditEvent for edit and NewEntityAuditEventFormGroupInput for create.
 */
type EntityAuditEventFormGroupInput = IEntityAuditEvent | PartialWithRequiredKeyOf<NewEntityAuditEvent>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IEntityAuditEvent | NewEntityAuditEvent> = Omit<T, 'modifiedDate'> & {
  modifiedDate?: string | null;
};

type EntityAuditEventFormRawValue = FormValueOf<IEntityAuditEvent>;

type NewEntityAuditEventFormRawValue = FormValueOf<NewEntityAuditEvent>;

type EntityAuditEventFormDefaults = Pick<NewEntityAuditEvent, 'id' | 'modifiedDate'>;

type EntityAuditEventFormGroupContent = {
  id: FormControl<EntityAuditEventFormRawValue['id'] | NewEntityAuditEvent['id']>;
  entityId: FormControl<EntityAuditEventFormRawValue['entityId']>;
  entityType: FormControl<EntityAuditEventFormRawValue['entityType']>;
  action: FormControl<EntityAuditEventFormRawValue['action']>;
  entityValue: FormControl<EntityAuditEventFormRawValue['entityValue']>;
  commitVersion: FormControl<EntityAuditEventFormRawValue['commitVersion']>;
  modifiedBy: FormControl<EntityAuditEventFormRawValue['modifiedBy']>;
  modifiedDate: FormControl<EntityAuditEventFormRawValue['modifiedDate']>;
};

export type EntityAuditEventFormGroup = FormGroup<EntityAuditEventFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EntityAuditEventFormService {
  createEntityAuditEventFormGroup(entityAuditEvent?: EntityAuditEventFormGroupInput): EntityAuditEventFormGroup {
    const entityAuditEventRawValue = this.convertEntityAuditEventToEntityAuditEventRawValue({
      ...this.getFormDefaults(),
      ...(entityAuditEvent ?? { id: null }),
    });
    return new FormGroup<EntityAuditEventFormGroupContent>({
      id: new FormControl(
        { value: entityAuditEventRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      entityId: new FormControl(entityAuditEventRawValue.entityId, {
        validators: [Validators.required],
      }),
      entityType: new FormControl(entityAuditEventRawValue.entityType, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      action: new FormControl(entityAuditEventRawValue.action, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      entityValue: new FormControl(entityAuditEventRawValue.entityValue),
      commitVersion: new FormControl(entityAuditEventRawValue.commitVersion),
      modifiedBy: new FormControl(entityAuditEventRawValue.modifiedBy, {
        validators: [Validators.maxLength(100)],
      }),
      modifiedDate: new FormControl(entityAuditEventRawValue.modifiedDate, {
        validators: [Validators.required],
      }),
    });
  }

  getEntityAuditEvent(form: EntityAuditEventFormGroup): IEntityAuditEvent | NewEntityAuditEvent {
    return this.convertEntityAuditEventRawValueToEntityAuditEvent(
      form.getRawValue() as EntityAuditEventFormRawValue | NewEntityAuditEventFormRawValue,
    );
  }

  resetForm(form: EntityAuditEventFormGroup, entityAuditEvent: EntityAuditEventFormGroupInput): void {
    const entityAuditEventRawValue = this.convertEntityAuditEventToEntityAuditEventRawValue({
      ...this.getFormDefaults(),
      ...entityAuditEvent,
    });
    form.reset({
      ...entityAuditEventRawValue,
      id: { value: entityAuditEventRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): EntityAuditEventFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      modifiedDate: currentTime,
    };
  }

  private convertEntityAuditEventRawValueToEntityAuditEvent(
    rawEntityAuditEvent: EntityAuditEventFormRawValue | NewEntityAuditEventFormRawValue,
  ): IEntityAuditEvent | NewEntityAuditEvent {
    return {
      ...rawEntityAuditEvent,
      modifiedDate: dayjs(rawEntityAuditEvent.modifiedDate, DATE_TIME_FORMAT),
    };
  }

  private convertEntityAuditEventToEntityAuditEventRawValue(
    entityAuditEvent: IEntityAuditEvent | (Partial<NewEntityAuditEvent> & EntityAuditEventFormDefaults),
  ): EntityAuditEventFormRawValue | PartialWithRequiredKeyOf<NewEntityAuditEventFormRawValue> {
    return {
      ...entityAuditEvent,
      modifiedDate: entityAuditEvent.modifiedDate ? entityAuditEvent.modifiedDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
