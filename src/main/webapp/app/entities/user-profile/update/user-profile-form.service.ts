import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IUserProfile, NewUserProfile } from '../user-profile.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUserProfile for edit and NewUserProfileFormGroupInput for create.
 */
type UserProfileFormGroupInput = IUserProfile | PartialWithRequiredKeyOf<NewUserProfile>;

type UserProfileFormDefaults = Pick<NewUserProfile, 'id' | 'isActive'>;

type UserProfileFormGroupContent = {
  id: FormControl<IUserProfile['id'] | NewUserProfile['id']>;
  keycloakId: FormControl<IUserProfile['keycloakId']>;
  firstName: FormControl<IUserProfile['firstName']>;
  lastName: FormControl<IUserProfile['lastName']>;
  email: FormControl<IUserProfile['email']>;
  phone: FormControl<IUserProfile['phone']>;
  department: FormControl<IUserProfile['department']>;
  jobTitle: FormControl<IUserProfile['jobTitle']>;
  isActive: FormControl<IUserProfile['isActive']>;
  client: FormControl<IUserProfile['client']>;
};

export type UserProfileFormGroup = FormGroup<UserProfileFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UserProfileFormService {
  createUserProfileFormGroup(userProfile?: UserProfileFormGroupInput): UserProfileFormGroup {
    const userProfileRawValue = {
      ...this.getFormDefaults(),
      ...(userProfile ?? { id: null }),
    };
    return new FormGroup<UserProfileFormGroupContent>({
      id: new FormControl(
        { value: userProfileRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      keycloakId: new FormControl(userProfileRawValue.keycloakId, {
        validators: [Validators.required, Validators.maxLength(36)],
      }),
      firstName: new FormControl(userProfileRawValue.firstName, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      lastName: new FormControl(userProfileRawValue.lastName, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      email: new FormControl(userProfileRawValue.email, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      phone: new FormControl(userProfileRawValue.phone, {
        validators: [Validators.maxLength(20)],
      }),
      department: new FormControl(userProfileRawValue.department, {
        validators: [Validators.maxLength(100)],
      }),
      jobTitle: new FormControl(userProfileRawValue.jobTitle, {
        validators: [Validators.maxLength(100)],
      }),
      isActive: new FormControl(userProfileRawValue.isActive, {
        validators: [Validators.required],
      }),
      client: new FormControl(userProfileRawValue.client),
    });
  }

  getUserProfile(form: UserProfileFormGroup): IUserProfile | NewUserProfile {
    return form.getRawValue() as IUserProfile | NewUserProfile;
  }

  resetForm(form: UserProfileFormGroup, userProfile: UserProfileFormGroupInput): void {
    const userProfileRawValue = { ...this.getFormDefaults(), ...userProfile };
    form.reset({
      ...userProfileRawValue,
      id: { value: userProfileRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): UserProfileFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
