import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAttachment, NewAttachment } from '../attachment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAttachment for edit and NewAttachmentFormGroupInput for create.
 */
type AttachmentFormGroupInput = IAttachment | PartialWithRequiredKeyOf<NewAttachment>;

type AttachmentFormDefaults = Pick<NewAttachment, 'id'>;

type AttachmentFormGroupContent = {
  id: FormControl<IAttachment['id'] | NewAttachment['id']>;
  fileName: FormControl<IAttachment['fileName']>;
  fileType: FormControl<IAttachment['fileType']>;
  fileSizeKb: FormControl<IAttachment['fileSizeKb']>;
  filePath: FormControl<IAttachment['filePath']>;
  source: FormControl<IAttachment['source']>;
  comment: FormControl<IAttachment['comment']>;
  uploadedBy: FormControl<IAttachment['uploadedBy']>;
  ticket: FormControl<IAttachment['ticket']>;
};

export type AttachmentFormGroup = FormGroup<AttachmentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AttachmentFormService {
  createAttachmentFormGroup(attachment?: AttachmentFormGroupInput): AttachmentFormGroup {
    const attachmentRawValue = {
      ...this.getFormDefaults(),
      ...(attachment ?? { id: null }),
    };
    return new FormGroup<AttachmentFormGroupContent>({
      id: new FormControl(
        { value: attachmentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      fileName: new FormControl(attachmentRawValue.fileName, {
        validators: [Validators.required, Validators.maxLength(255)],
      }),
      fileType: new FormControl(attachmentRawValue.fileType, {
        validators: [Validators.maxLength(100)],
      }),
      fileSizeKb: new FormControl(attachmentRawValue.fileSizeKb),
      filePath: new FormControl(attachmentRawValue.filePath, {
        validators: [Validators.required, Validators.maxLength(500)],
      }),
      source: new FormControl(attachmentRawValue.source, {
        validators: [Validators.required],
      }),
      comment: new FormControl(attachmentRawValue.comment),
      uploadedBy: new FormControl(attachmentRawValue.uploadedBy, {
        validators: [Validators.required],
      }),
      ticket: new FormControl(attachmentRawValue.ticket, {
        validators: [Validators.required],
      }),
    });
  }

  getAttachment(form: AttachmentFormGroup): IAttachment | NewAttachment {
    return form.getRawValue() as IAttachment | NewAttachment;
  }

  resetForm(form: AttachmentFormGroup, attachment: AttachmentFormGroupInput): void {
    const attachmentRawValue = { ...this.getFormDefaults(), ...attachment };
    form.reset({
      ...attachmentRawValue,
      id: { value: attachmentRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AttachmentFormDefaults {
    return {
      id: null,
    };
  }
}
