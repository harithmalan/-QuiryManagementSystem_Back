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
import { IClient } from 'app/entities/client/client.model';
import { ClientService } from 'app/entities/client/service/client.service';
import { TicketCategory } from 'app/entities/enumerations/ticket-category.model';
import { IProject } from 'app/entities/project/project.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { TicketService } from '../service/ticket.service';
import { ITicket } from '../ticket.model';

import { TicketFormGroup, TicketFormService } from './ticket-form.service';
import { AlertErrorModel } from 'app/shared/alert/alert-error.model';
import { ProjectService } from 'app/entities/project/service/project.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { TicketStatus } from 'app/entities/enumerations/ticket-status.model';
import { InquiryLevel } from 'app/entities/enumerations/inquiry-level.model';

@Component({
  selector: 'jhi-ticket-update',
  templateUrl: './ticket-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TicketUpdate implements OnInit {
  readonly isSaving = signal(false);
  ticket: ITicket | null = null;
  ticketCategoryValues = Object.keys(TicketCategory);
  ticketPriorityValues = Object.keys(TicketPriority);
  ticketStatusValues = Object.keys(TicketStatus);
  inquiryLevelValues = Object.keys(InquiryLevel);

  projectsSharedCollection = signal<IProject[]>([]);
  clientsSharedCollection = signal<IClient[]>([]);
  userProfilesSharedCollection = signal<IUserProfile[]>([]);

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected ticketService = inject(TicketService);
  protected ticketFormService = inject(TicketFormService);
  protected projectService = inject(ProjectService);
  protected clientService = inject(ClientService);
  protected userProfileService = inject(UserProfileService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TicketFormGroup = this.ticketFormService.createTicketFormGroup();

  compareProject = (o1: IProject | null, o2: IProject | null): boolean => this.projectService.compareProject(o1, o2);

  compareClient = (o1: IClient | null, o2: IClient | null): boolean => this.clientService.compareClient(o1, o2);

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ ticket }) => {
      this.ticket = ticket;
      if (ticket) {
        this.updateForm(ticket);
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
    const ticket = this.ticketFormService.getTicket(this.editForm);
    if (ticket.id === null) {
      this.subscribeToSaveResponse(this.ticketService.create(ticket));
    } else {
      this.subscribeToSaveResponse(this.ticketService.update(ticket));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITicket | null>): void {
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

  protected updateForm(ticket: ITicket): void {
    this.ticket = ticket;
    this.ticketFormService.resetForm(this.editForm, ticket);

    this.projectsSharedCollection.update(projects =>
      this.projectService.addProjectToCollectionIfMissing<IProject>(projects, ticket.project),
    );
    this.clientsSharedCollection.update(clients => this.clientService.addClientToCollectionIfMissing<IClient>(clients, ticket.client));
    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, ticket.createdBy, ticket.assignedTo),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.projectService
      .query()
      .pipe(map((res: HttpResponse<IProject[]>) => res.body ?? []))
      .pipe(map((projects: IProject[]) => this.projectService.addProjectToCollectionIfMissing<IProject>(projects, this.ticket?.project)))
      .subscribe((projects: IProject[]) => this.projectsSharedCollection.set(projects));

    this.clientService
      .query()
      .pipe(map((res: HttpResponse<IClient[]>) => res.body ?? []))
      .pipe(map((clients: IClient[]) => this.clientService.addClientToCollectionIfMissing<IClient>(clients, this.ticket?.client)))
      .subscribe((clients: IClient[]) => this.clientsSharedCollection.set(clients));

    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
            userProfiles,
            this.ticket?.createdBy,
            this.ticket?.assignedTo,
          ),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));
  }
}
