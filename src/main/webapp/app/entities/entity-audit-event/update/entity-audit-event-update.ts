import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { AlertErrorModel } from 'app/shared/alert/alert-error.model';
import { TranslateDirective } from 'app/shared/language';
import { IEntityAuditEvent } from '../entity-audit-event.model';
import { EntityAuditEventService } from '../service/entity-audit-event.service';

import { EntityAuditEventFormGroup, EntityAuditEventFormService } from './entity-audit-event-form.service';

@Component({
  selector: 'jhi-entity-audit-event-update',
  templateUrl: './entity-audit-event-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class EntityAuditEventUpdate implements OnInit {
  readonly isSaving = signal(false);
  entityAuditEvent: IEntityAuditEvent | null = null;

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected entityAuditEventService = inject(EntityAuditEventService);
  protected entityAuditEventFormService = inject(EntityAuditEventFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EntityAuditEventFormGroup = this.entityAuditEventFormService.createEntityAuditEventFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ entityAuditEvent }) => {
      this.entityAuditEvent = entityAuditEvent;
      if (entityAuditEvent) {
        this.updateForm(entityAuditEvent);
      }
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertErrorModel>('quieryMsApp.error', { ...err, key: `error.file.${err.key}` })),
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const entityAuditEvent = this.entityAuditEventFormService.getEntityAuditEvent(this.editForm);
    if (entityAuditEvent.id === null) {
      this.subscribeToSaveResponse(this.entityAuditEventService.create(entityAuditEvent));
    } else {
      this.subscribeToSaveResponse(this.entityAuditEventService.update(entityAuditEvent));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEntityAuditEvent | null>): void {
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

  protected updateForm(entityAuditEvent: IEntityAuditEvent): void {
    this.entityAuditEvent = entityAuditEvent;
    this.entityAuditEventFormService.resetForm(this.editForm, entityAuditEvent);
  }
}
