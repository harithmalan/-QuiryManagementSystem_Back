import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { TicketService } from 'app/entities/ticket/service/ticket.service';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IEscalationLog } from '../escalation-log.model';
import { EscalationLogService } from '../service/escalation-log.service';

import { EscalationLogFormGroup, EscalationLogFormService } from './escalation-log-form.service';
import { AlertErrorModel } from 'app/shared/alert/alert-error.model';
import { InquiryLevel } from 'app/entities/enumerations/inquiry-level.model';
import { EscalationReason } from 'app/entities/enumerations/escalation-reason.model';

@Component({
  selector: 'jhi-escalation-log-update',
  templateUrl: './escalation-log-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class EscalationLogUpdate implements OnInit {
  readonly isSaving = signal(false);
  escalationLog: IEscalationLog | null = null;
  inquiryLevelValues = Object.keys(InquiryLevel);
  escalationReasonValues = Object.keys(EscalationReason);

  userProfilesSharedCollection = signal<IUserProfile[]>([]);
  ticketsSharedCollection = signal<ITicket[]>([]);

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected escalationLogService = inject(EscalationLogService);
  protected escalationLogFormService = inject(EscalationLogFormService);
  protected userProfileService = inject(UserProfileService);
  protected ticketService = inject(TicketService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EscalationLogFormGroup = this.escalationLogFormService.createEscalationLogFormGroup();

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareTicket = (o1: ITicket | null, o2: ITicket | null): boolean => this.ticketService.compareTicket(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ escalationLog }) => {
      this.escalationLog = escalationLog;
      if (escalationLog) {
        this.updateForm(escalationLog);
      }

      this.loadRelationshipsOptions();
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
    const escalationLog = this.escalationLogFormService.getEscalationLog(this.editForm);
    if (escalationLog.id === null) {
      this.subscribeToSaveResponse(this.escalationLogService.create(escalationLog));
    } else {
      this.subscribeToSaveResponse(this.escalationLogService.update(escalationLog));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEscalationLog | null>): void {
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

  protected updateForm(escalationLog: IEscalationLog): void {
    this.escalationLog = escalationLog;
    this.escalationLogFormService.resetForm(this.editForm, escalationLog);

    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
        userProfiles,
        escalationLog.escalatedBy,
        escalationLog.assignedTo,
      ),
    );
    this.ticketsSharedCollection.update(tickets =>
      this.ticketService.addTicketToCollectionIfMissing<ITicket>(tickets, escalationLog.ticket),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
            userProfiles,
            this.escalationLog?.escalatedBy,
            this.escalationLog?.assignedTo,
          ),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));

    this.ticketService
      .query()
      .pipe(map((res: HttpResponse<ITicket[]>) => res.body ?? []))
      .pipe(map((tickets: ITicket[]) => this.ticketService.addTicketToCollectionIfMissing<ITicket>(tickets, this.escalationLog?.ticket)))
      .subscribe((tickets: ITicket[]) => this.ticketsSharedCollection.set(tickets));
  }
}
