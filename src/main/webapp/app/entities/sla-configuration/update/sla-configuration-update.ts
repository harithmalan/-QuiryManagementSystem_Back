import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { SlaConfigurationService } from '../service/sla-configuration.service';
import { ISlaConfiguration } from '../sla-configuration.model';

import { SlaConfigurationFormGroup, SlaConfigurationFormService } from './sla-configuration-form.service';

@Component({
  selector: 'jhi-sla-configuration-update',
  templateUrl: './sla-configuration-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class SlaConfigurationUpdate implements OnInit {
  readonly isSaving = signal(false);
  slaConfiguration: ISlaConfiguration | null = null;
  ticketPriorityValues = Object.keys(TicketPriority);

  protected slaConfigurationService = inject(SlaConfigurationService);
  protected slaConfigurationFormService = inject(SlaConfigurationFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: SlaConfigurationFormGroup = this.slaConfigurationFormService.createSlaConfigurationFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ slaConfiguration }) => {
      this.slaConfiguration = slaConfiguration;
      if (slaConfiguration) {
        this.updateForm(slaConfiguration);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const slaConfiguration = this.slaConfigurationFormService.getSlaConfiguration(this.editForm);
    if (slaConfiguration.id === null) {
      this.subscribeToSaveResponse(this.slaConfigurationService.create(slaConfiguration));
    } else {
      this.subscribeToSaveResponse(this.slaConfigurationService.update(slaConfiguration));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ISlaConfiguration | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(slaConfiguration: ISlaConfiguration): void {
    this.slaConfiguration = slaConfiguration;
    this.slaConfigurationFormService.resetForm(this.editForm, slaConfiguration);
  }
}
