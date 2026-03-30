import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IClient, NewClient } from '../client.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IClient for edit and NewClientFormGroupInput for create.
 */
type ClientFormGroupInput = IClient | PartialWithRequiredKeyOf<NewClient>;

type ClientFormDefaults = Pick<NewClient, 'id'>;

type ClientFormGroupContent = {
  id: FormControl<IClient['id'] | NewClient['id']>;
  companyName: FormControl<IClient['companyName']>;
  contactEmail: FormControl<IClient['contactEmail']>;
  contactPhone: FormControl<IClient['contactPhone']>;
  address: FormControl<IClient['address']>;
  warrantyStart: FormControl<IClient['warrantyStart']>;
  warrantyEnd: FormControl<IClient['warrantyEnd']>;
  supportStart: FormControl<IClient['supportStart']>;
  supportEnd: FormControl<IClient['supportEnd']>;
  status: FormControl<IClient['status']>;
  notes: FormControl<IClient['notes']>;
};

export type ClientFormGroup = FormGroup<ClientFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ClientFormService {
  createClientFormGroup(client?: ClientFormGroupInput): ClientFormGroup {
    const clientRawValue = {
      ...this.getFormDefaults(),
      ...(client ?? { id: null }),
    };
    return new FormGroup<ClientFormGroupContent>({
      id: new FormControl(
        { value: clientRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      companyName: new FormControl(clientRawValue.companyName, {
        validators: [Validators.required, Validators.minLength(2), Validators.maxLength(100)],
      }),
      contactEmail: new FormControl(clientRawValue.contactEmail, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      contactPhone: new FormControl(clientRawValue.contactPhone, {
        validators: [Validators.maxLength(20)],
      }),
      address: new FormControl(clientRawValue.address),
      warrantyStart: new FormControl(clientRawValue.warrantyStart, {
        validators: [Validators.required],
      }),
      warrantyEnd: new FormControl(clientRawValue.warrantyEnd, {
        validators: [Validators.required],
      }),
      supportStart: new FormControl(clientRawValue.supportStart),
      supportEnd: new FormControl(clientRawValue.supportEnd),
      status: new FormControl(clientRawValue.status, {
        validators: [Validators.required],
      }),
      notes: new FormControl(clientRawValue.notes),
    });
  }

  getClient(form: ClientFormGroup): IClient | NewClient {
    return form.getRawValue() as IClient | NewClient;
  }

  resetForm(form: ClientFormGroup, client: ClientFormGroupInput): void {
    const clientRawValue = { ...this.getFormDefaults(), ...client };
    form.reset({
      ...clientRawValue,
      id: { value: clientRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ClientFormDefaults {
    return {
      id: null,
    };
  }
}
