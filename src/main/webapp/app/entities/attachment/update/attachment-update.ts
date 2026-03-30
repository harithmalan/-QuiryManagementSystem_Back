import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { AttachmentSource } from 'app/entities/enumerations/attachment-source.model';
import { TicketService } from 'app/entities/ticket/service/ticket.service';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { TicketCommentService } from 'app/entities/ticket-comment/service/ticket-comment.service';
import { ITicketComment } from 'app/entities/ticket-comment/ticket-comment.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IAttachment } from '../attachment.model';
import { AttachmentService } from '../service/attachment.service';

import { AttachmentFormGroup, AttachmentFormService } from './attachment-form.service';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';

@Component({
  selector: 'jhi-attachment-update',
  templateUrl: './attachment-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class AttachmentUpdate implements OnInit {
  readonly isSaving = signal(false);
  attachment: IAttachment | null = null;
  attachmentSourceValues = Object.keys(AttachmentSource);

  ticketCommentsSharedCollection = signal<ITicketComment[]>([]);
  userProfilesSharedCollection = signal<IUserProfile[]>([]);
  ticketsSharedCollection = signal<ITicket[]>([]);

  protected attachmentService = inject(AttachmentService);
  protected attachmentFormService = inject(AttachmentFormService);
  protected ticketCommentService = inject(TicketCommentService);
  protected userProfileService = inject(UserProfileService);
  protected ticketService = inject(TicketService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AttachmentFormGroup = this.attachmentFormService.createAttachmentFormGroup();

  compareTicketComment = (o1: ITicketComment | null, o2: ITicketComment | null): boolean =>
    this.ticketCommentService.compareTicketComment(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareTicket = (o1: ITicket | null, o2: ITicket | null): boolean => this.ticketService.compareTicket(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ attachment }) => {
      this.attachment = attachment;
      if (attachment) {
        this.updateForm(attachment);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const attachment = this.attachmentFormService.getAttachment(this.editForm);
    if (attachment.id === null) {
      this.subscribeToSaveResponse(this.attachmentService.create(attachment));
    } else {
      this.subscribeToSaveResponse(this.attachmentService.update(attachment));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAttachment | null>): void {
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

  protected updateForm(attachment: IAttachment): void {
    this.attachment = attachment;
    this.attachmentFormService.resetForm(this.editForm, attachment);

    this.ticketCommentsSharedCollection.update(ticketComments =>
      this.ticketCommentService.addTicketCommentToCollectionIfMissing<ITicketComment>(ticketComments, attachment.comment),
    );
    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, attachment.uploadedBy),
    );
    this.ticketsSharedCollection.update(tickets => this.ticketService.addTicketToCollectionIfMissing<ITicket>(tickets, attachment.ticket));
  }

  protected loadRelationshipsOptions(): void {
    this.ticketCommentService
      .query()
      .pipe(map((res: HttpResponse<ITicketComment[]>) => res.body ?? []))
      .pipe(
        map((ticketComments: ITicketComment[]) =>
          this.ticketCommentService.addTicketCommentToCollectionIfMissing<ITicketComment>(ticketComments, this.attachment?.comment),
        ),
      )
      .subscribe((ticketComments: ITicketComment[]) => this.ticketCommentsSharedCollection.set(ticketComments));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.attachment?.uploadedBy),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));

    this.ticketService
      .query()
      .pipe(map((res: HttpResponse<ITicket[]>) => res.body ?? []))
      .pipe(map((tickets: ITicket[]) => this.ticketService.addTicketToCollectionIfMissing<ITicket>(tickets, this.attachment?.ticket)))
      .subscribe((tickets: ITicket[]) => this.ticketsSharedCollection.set(tickets));
  }
}
