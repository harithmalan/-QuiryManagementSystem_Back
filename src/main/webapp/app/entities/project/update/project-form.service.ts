import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IProject, NewProject } from '../project.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProject for edit and NewProjectFormGroupInput for create.
 */
type ProjectFormGroupInput = IProject | PartialWithRequiredKeyOf<NewProject>;

type ProjectFormDefaults = Pick<NewProject, 'id' | 'isActive'>;

type ProjectFormGroupContent = {
  id: FormControl<IProject['id'] | NewProject['id']>;
  projectName: FormControl<IProject['projectName']>;
  projectCode: FormControl<IProject['projectCode']>;
  description: FormControl<IProject['description']>;
  startDate: FormControl<IProject['startDate']>;
  goLiveDate: FormControl<IProject['goLiveDate']>;
  isActive: FormControl<IProject['isActive']>;
  client: FormControl<IProject['client']>;
};

export type ProjectFormGroup = FormGroup<ProjectFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProjectFormService {
  createProjectFormGroup(project?: ProjectFormGroupInput): ProjectFormGroup {
    const projectRawValue = {
      ...this.getFormDefaults(),
      ...(project ?? { id: null }),
    };
    return new FormGroup<ProjectFormGroupContent>({
      id: new FormControl(
        { value: projectRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      projectName: new FormControl(projectRawValue.projectName, {
        validators: [Validators.required, Validators.minLength(2), Validators.maxLength(150)],
      }),
      projectCode: new FormControl(projectRawValue.projectCode, {
        validators: [Validators.required, Validators.maxLength(50)],
      }),
      description: new FormControl(projectRawValue.description),
      startDate: new FormControl(projectRawValue.startDate),
      goLiveDate: new FormControl(projectRawValue.goLiveDate),
      isActive: new FormControl(projectRawValue.isActive, {
        validators: [Validators.required],
      }),
      client: new FormControl(projectRawValue.client, {
        validators: [Validators.required],
      }),
    });
  }

  getProject(form: ProjectFormGroup): IProject | NewProject {
    return form.getRawValue() as IProject | NewProject;
  }

  resetForm(form: ProjectFormGroup, project: ProjectFormGroupInput): void {
    const projectRawValue = { ...this.getFormDefaults(), ...project };
    form.reset({
      ...projectRawValue,
      id: { value: projectRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ProjectFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
