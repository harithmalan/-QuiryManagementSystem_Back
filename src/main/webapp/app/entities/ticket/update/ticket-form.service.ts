import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITicket, NewTicket } from '../ticket.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITicket for edit and NewTicketFormGroupInput for create.
 */
type TicketFormGroupInput = ITicket | PartialWithRequiredKeyOf<NewTicket>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITicket | NewTicket> = Omit<T, 'slaDeadline' | 'resolvedAt' | 'closedAt'> & {
  slaDeadline?: string | null;
  resolvedAt?: string | null;
  closedAt?: string | null;
};

type TicketFormRawValue = FormValueOf<ITicket>;

type NewTicketFormRawValue = FormValueOf<NewTicket>;

type TicketFormDefaults = Pick<NewTicket, 'id' | 'slaDeadline' | 'resolvedAt' | 'closedAt' | 'clientConfirmed'>;

type TicketFormGroupContent = {
  id: FormControl<TicketFormRawValue['id'] | NewTicket['id']>;
  ticketNumber: FormControl<TicketFormRawValue['ticketNumber']>;
  title: FormControl<TicketFormRawValue['title']>;
  description: FormControl<TicketFormRawValue['description']>;
  category: FormControl<TicketFormRawValue['category']>;
  priority: FormControl<TicketFormRawValue['priority']>;
  status: FormControl<TicketFormRawValue['status']>;
  inquiryLevel: FormControl<TicketFormRawValue['inquiryLevel']>;
  slaDeadline: FormControl<TicketFormRawValue['slaDeadline']>;
  resolvedAt: FormControl<TicketFormRawValue['resolvedAt']>;
  closedAt: FormControl<TicketFormRawValue['closedAt']>;
  resolutionDetails: FormControl<TicketFormRawValue['resolutionDetails']>;
  clientConfirmed: FormControl<TicketFormRawValue['clientConfirmed']>;
  reopenReason: FormControl<TicketFormRawValue['reopenReason']>;
  project: FormControl<TicketFormRawValue['project']>;
  client: FormControl<TicketFormRawValue['client']>;
  createdBy: FormControl<TicketFormRawValue['createdBy']>;
  assignedTo: FormControl<TicketFormRawValue['assignedTo']>;
};

export type TicketFormGroup = FormGroup<TicketFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TicketFormService {
  createTicketFormGroup(ticket?: TicketFormGroupInput): TicketFormGroup {
    const ticketRawValue = this.convertTicketToTicketRawValue({
      ...this.getFormDefaults(),
      ...(ticket ?? { id: null }),
    });
    return new FormGroup<TicketFormGroupContent>({
      id: new FormControl(
        { value: ticketRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      ticketNumber: new FormControl(ticketRawValue.ticketNumber, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      title: new FormControl(ticketRawValue.title, {
        validators: [Validators.required, Validators.minLength(5), Validators.maxLength(200)],
      }),
      description: new FormControl(ticketRawValue.description, {
        validators: [Validators.required],
      }),
      category: new FormControl(ticketRawValue.category, {
        validators: [Validators.required],
      }),
      priority: new FormControl(ticketRawValue.priority, {
        validators: [Validators.required],
      }),
      status: new FormControl(ticketRawValue.status, {
        validators: [Validators.required],
      }),
      inquiryLevel: new FormControl(ticketRawValue.inquiryLevel, {
        validators: [Validators.required],
      }),
      slaDeadline: new FormControl(ticketRawValue.slaDeadline),
      resolvedAt: new FormControl(ticketRawValue.resolvedAt),
      closedAt: new FormControl(ticketRawValue.closedAt),
      resolutionDetails: new FormControl(ticketRawValue.resolutionDetails),
      clientConfirmed: new FormControl(ticketRawValue.clientConfirmed),
      reopenReason: new FormControl(ticketRawValue.reopenReason),
      project: new FormControl(ticketRawValue.project, {
        validators: [Validators.required],
      }),
      client: new FormControl(ticketRawValue.client, {
        validators: [Validators.required],
      }),
      createdBy: new FormControl(ticketRawValue.createdBy, {
        validators: [Validators.required],
      }),
      assignedTo: new FormControl(ticketRawValue.assignedTo),
    });
  }

  getTicket(form: TicketFormGroup): ITicket | NewTicket {
    return this.convertTicketRawValueToTicket(form.getRawValue() as TicketFormRawValue | NewTicketFormRawValue);
  }

  resetForm(form: TicketFormGroup, ticket: TicketFormGroupInput): void {
    const ticketRawValue = this.convertTicketToTicketRawValue({ ...this.getFormDefaults(), ...ticket });
    form.reset({
      ...ticketRawValue,
      id: { value: ticketRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TicketFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      slaDeadline: currentTime,
      resolvedAt: currentTime,
      closedAt: currentTime,
      clientConfirmed: false,
    };
  }

  private convertTicketRawValueToTicket(rawTicket: TicketFormRawValue | NewTicketFormRawValue): ITicket | NewTicket {
    return {
      ...rawTicket,
      slaDeadline: dayjs(rawTicket.slaDeadline, DATE_TIME_FORMAT),
      resolvedAt: dayjs(rawTicket.resolvedAt, DATE_TIME_FORMAT),
      closedAt: dayjs(rawTicket.closedAt, DATE_TIME_FORMAT),
    };
  }

  private convertTicketToTicketRawValue(
    ticket: ITicket | (Partial<NewTicket> & TicketFormDefaults),
  ): TicketFormRawValue | PartialWithRequiredKeyOf<NewTicketFormRawValue> {
    return {
      ...ticket,
      slaDeadline: ticket.slaDeadline ? ticket.slaDeadline.format(DATE_TIME_FORMAT) : undefined,
      resolvedAt: ticket.resolvedAt ? ticket.resolvedAt.format(DATE_TIME_FORMAT) : undefined,
      closedAt: ticket.closedAt ? ticket.closedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
