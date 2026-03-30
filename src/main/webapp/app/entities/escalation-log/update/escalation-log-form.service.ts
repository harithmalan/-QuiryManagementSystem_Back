import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IEscalationLog, NewEscalationLog } from '../escalation-log.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEscalationLog for edit and NewEscalationLogFormGroupInput for create.
 */
type EscalationLogFormGroupInput = IEscalationLog | PartialWithRequiredKeyOf<NewEscalationLog>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IEscalationLog | NewEscalationLog> = Omit<T, 'escalatedAt'> & {
  escalatedAt?: string | null;
};

type EscalationLogFormRawValue = FormValueOf<IEscalationLog>;

type NewEscalationLogFormRawValue = FormValueOf<NewEscalationLog>;

type EscalationLogFormDefaults = Pick<NewEscalationLog, 'id' | 'escalatedAt'>;

type EscalationLogFormGroupContent = {
  id: FormControl<EscalationLogFormRawValue['id'] | NewEscalationLog['id']>;
  fromLevel: FormControl<EscalationLogFormRawValue['fromLevel']>;
  toLevel: FormControl<EscalationLogFormRawValue['toLevel']>;
  reason: FormControl<EscalationLogFormRawValue['reason']>;
  details: FormControl<EscalationLogFormRawValue['details']>;
  escalatedAt: FormControl<EscalationLogFormRawValue['escalatedAt']>;
  escalatedBy: FormControl<EscalationLogFormRawValue['escalatedBy']>;
  assignedTo: FormControl<EscalationLogFormRawValue['assignedTo']>;
  ticket: FormControl<EscalationLogFormRawValue['ticket']>;
};

export type EscalationLogFormGroup = FormGroup<EscalationLogFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EscalationLogFormService {
  createEscalationLogFormGroup(escalationLog?: EscalationLogFormGroupInput): EscalationLogFormGroup {
    const escalationLogRawValue = this.convertEscalationLogToEscalationLogRawValue({
      ...this.getFormDefaults(),
      ...(escalationLog ?? { id: null }),
    });
    return new FormGroup<EscalationLogFormGroupContent>({
      id: new FormControl(
        { value: escalationLogRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      fromLevel: new FormControl(escalationLogRawValue.fromLevel, {
        validators: [Validators.required],
      }),
      toLevel: new FormControl(escalationLogRawValue.toLevel, {
        validators: [Validators.required],
      }),
      reason: new FormControl(escalationLogRawValue.reason, {
        validators: [Validators.required],
      }),
      details: new FormControl(escalationLogRawValue.details),
      escalatedAt: new FormControl(escalationLogRawValue.escalatedAt, {
        validators: [Validators.required],
      }),
      escalatedBy: new FormControl(escalationLogRawValue.escalatedBy, {
        validators: [Validators.required],
      }),
      assignedTo: new FormControl(escalationLogRawValue.assignedTo),
      ticket: new FormControl(escalationLogRawValue.ticket, {
        validators: [Validators.required],
      }),
    });
  }

  getEscalationLog(form: EscalationLogFormGroup): IEscalationLog | NewEscalationLog {
    return this.convertEscalationLogRawValueToEscalationLog(form.getRawValue() as EscalationLogFormRawValue | NewEscalationLogFormRawValue);
  }

  resetForm(form: EscalationLogFormGroup, escalationLog: EscalationLogFormGroupInput): void {
    const escalationLogRawValue = this.convertEscalationLogToEscalationLogRawValue({ ...this.getFormDefaults(), ...escalationLog });
    form.reset({
      ...escalationLogRawValue,
      id: { value: escalationLogRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): EscalationLogFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      escalatedAt: currentTime,
    };
  }

  private convertEscalationLogRawValueToEscalationLog(
    rawEscalationLog: EscalationLogFormRawValue | NewEscalationLogFormRawValue,
  ): IEscalationLog | NewEscalationLog {
    return {
      ...rawEscalationLog,
      escalatedAt: dayjs(rawEscalationLog.escalatedAt, DATE_TIME_FORMAT),
    };
  }

  private convertEscalationLogToEscalationLogRawValue(
    escalationLog: IEscalationLog | (Partial<NewEscalationLog> & EscalationLogFormDefaults),
  ): EscalationLogFormRawValue | PartialWithRequiredKeyOf<NewEscalationLogFormRawValue> {
    return {
      ...escalationLog,
      escalatedAt: escalationLog.escalatedAt ? escalationLog.escalatedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
