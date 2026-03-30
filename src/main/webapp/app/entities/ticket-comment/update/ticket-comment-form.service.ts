import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITicketComment, NewTicketComment } from '../ticket-comment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITicketComment for edit and NewTicketCommentFormGroupInput for create.
 */
type TicketCommentFormGroupInput = ITicketComment | PartialWithRequiredKeyOf<NewTicketComment>;

type TicketCommentFormDefaults = Pick<NewTicketComment, 'id' | 'isInternal'>;

type TicketCommentFormGroupContent = {
  id: FormControl<ITicketComment['id'] | NewTicketComment['id']>;
  content: FormControl<ITicketComment['content']>;
  isInternal: FormControl<ITicketComment['isInternal']>;
  author: FormControl<ITicketComment['author']>;
  ticket: FormControl<ITicketComment['ticket']>;
};

export type TicketCommentFormGroup = FormGroup<TicketCommentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TicketCommentFormService {
  createTicketCommentFormGroup(ticketComment?: TicketCommentFormGroupInput): TicketCommentFormGroup {
    const ticketCommentRawValue = {
      ...this.getFormDefaults(),
      ...(ticketComment ?? { id: null }),
    };
    return new FormGroup<TicketCommentFormGroupContent>({
      id: new FormControl(
        { value: ticketCommentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      content: new FormControl(ticketCommentRawValue.content, {
        validators: [Validators.required],
      }),
      isInternal: new FormControl(ticketCommentRawValue.isInternal, {
        validators: [Validators.required],
      }),
      author: new FormControl(ticketCommentRawValue.author, {
        validators: [Validators.required],
      }),
      ticket: new FormControl(ticketCommentRawValue.ticket, {
        validators: [Validators.required],
      }),
    });
  }

  getTicketComment(form: TicketCommentFormGroup): ITicketComment | NewTicketComment {
    return form.getRawValue() as ITicketComment | NewTicketComment;
  }

  resetForm(form: TicketCommentFormGroup, ticketComment: TicketCommentFormGroupInput): void {
    const ticketCommentRawValue = { ...this.getFormDefaults(), ...ticketComment };
    form.reset({
      ...ticketCommentRawValue,
      id: { value: ticketCommentRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TicketCommentFormDefaults {
    return {
      id: null,
      isInternal: false,
    };
  }
}
