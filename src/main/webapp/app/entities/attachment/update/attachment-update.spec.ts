import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TicketService } from 'app/entities/ticket/service/ticket.service';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { TicketCommentService } from 'app/entities/ticket-comment/service/ticket-comment.service';
import { ITicketComment } from 'app/entities/ticket-comment/ticket-comment.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IAttachment } from '../attachment.model';
import { AttachmentService } from '../service/attachment.service';

import { AttachmentFormService } from './attachment-form.service';
import { AttachmentUpdate } from './attachment-update';

describe('Attachment Management Update Component', () => {
  let comp: AttachmentUpdate;
  let fixture: ComponentFixture<AttachmentUpdate>;
  let activatedRoute: ActivatedRoute;
  let attachmentFormService: AttachmentFormService;
  let attachmentService: AttachmentService;
  let ticketCommentService: TicketCommentService;
  let userProfileService: UserProfileService;
  let ticketService: TicketService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(AttachmentUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    attachmentFormService = TestBed.inject(AttachmentFormService);
    attachmentService = TestBed.inject(AttachmentService);
    ticketCommentService = TestBed.inject(TicketCommentService);
    userProfileService = TestBed.inject(UserProfileService);
    ticketService = TestBed.inject(TicketService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call TicketComment query and add missing value', () => {
      const attachment: IAttachment = { id: 16801 };
      const comment: ITicketComment = { id: 19527 };
      attachment.comment = comment;

      const ticketCommentCollection: ITicketComment[] = [{ id: 19527 }];
      vitest.spyOn(ticketCommentService, 'query').mockReturnValue(of(new HttpResponse({ body: ticketCommentCollection })));
      const additionalTicketComments = [comment];
      const expectedCollection: ITicketComment[] = [...additionalTicketComments, ...ticketCommentCollection];
      vitest.spyOn(ticketCommentService, 'addTicketCommentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      expect(ticketCommentService.query).toHaveBeenCalled();
      expect(ticketCommentService.addTicketCommentToCollectionIfMissing).toHaveBeenCalledWith(
        ticketCommentCollection,
        ...additionalTicketComments.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.ticketCommentsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call UserProfile query and add missing value', () => {
      const attachment: IAttachment = { id: 16801 };
      const uploadedBy: IUserProfile = { id: 22058 };
      attachment.uploadedBy = uploadedBy;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [uploadedBy];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Ticket query and add missing value', () => {
      const attachment: IAttachment = { id: 16801 };
      const ticket: ITicket = { id: 29380 };
      attachment.ticket = ticket;

      const ticketCollection: ITicket[] = [{ id: 29380 }];
      vitest.spyOn(ticketService, 'query').mockReturnValue(of(new HttpResponse({ body: ticketCollection })));
      const additionalTickets = [ticket];
      const expectedCollection: ITicket[] = [...additionalTickets, ...ticketCollection];
      vitest.spyOn(ticketService, 'addTicketToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      expect(ticketService.query).toHaveBeenCalled();
      expect(ticketService.addTicketToCollectionIfMissing).toHaveBeenCalledWith(
        ticketCollection,
        ...additionalTickets.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.ticketsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const attachment: IAttachment = { id: 16801 };
      const comment: ITicketComment = { id: 19527 };
      attachment.comment = comment;
      const uploadedBy: IUserProfile = { id: 22058 };
      attachment.uploadedBy = uploadedBy;
      const ticket: ITicket = { id: 29380 };
      attachment.ticket = ticket;

      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      expect(comp.ticketCommentsSharedCollection()).toContainEqual(comment);
      expect(comp.userProfilesSharedCollection()).toContainEqual(uploadedBy);
      expect(comp.ticketsSharedCollection()).toContainEqual(ticket);
      expect(comp.attachment).toEqual(attachment);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAttachment>();
      const attachment = { id: 8078 };
      vitest.spyOn(attachmentFormService, 'getAttachment').mockReturnValue(attachment);
      vitest.spyOn(attachmentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(attachment);
      saveSubject.complete();

      // THEN
      expect(attachmentFormService.getAttachment).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(attachmentService.update).toHaveBeenCalledWith(expect.objectContaining(attachment));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAttachment>();
      const attachment = { id: 8078 };
      vitest.spyOn(attachmentFormService, 'getAttachment').mockReturnValue({ id: null });
      vitest.spyOn(attachmentService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ attachment: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(attachment);
      saveSubject.complete();

      // THEN
      expect(attachmentFormService.getAttachment).toHaveBeenCalled();
      expect(attachmentService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAttachment>();
      const attachment = { id: 8078 };
      vitest.spyOn(attachmentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ attachment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(attachmentService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareTicketComment', () => {
      it('should forward to ticketCommentService', () => {
        const entity = { id: 19527 };
        const entity2 = { id: 17349 };
        vitest.spyOn(ticketCommentService, 'compareTicketComment');
        comp.compareTicketComment(entity, entity2);
        expect(ticketCommentService.compareTicketComment).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUserProfile', () => {
      it('should forward to userProfileService', () => {
        const entity = { id: 22058 };
        const entity2 = { id: 9009 };
        vitest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareTicket', () => {
      it('should forward to ticketService', () => {
        const entity = { id: 29380 };
        const entity2 = { id: 23717 };
        vitest.spyOn(ticketService, 'compareTicket');
        comp.compareTicket(entity, entity2);
        expect(ticketService.compareTicket).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
