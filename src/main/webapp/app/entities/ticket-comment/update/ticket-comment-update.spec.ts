import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TicketService } from 'app/entities/ticket/service/ticket.service';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { TicketCommentService } from '../service/ticket-comment.service';
import { ITicketComment } from '../ticket-comment.model';

import { TicketCommentFormService } from './ticket-comment-form.service';
import { TicketCommentUpdate } from './ticket-comment-update';

describe('TicketComment Management Update Component', () => {
  let comp: TicketCommentUpdate;
  let fixture: ComponentFixture<TicketCommentUpdate>;
  let activatedRoute: ActivatedRoute;
  let ticketCommentFormService: TicketCommentFormService;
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

    fixture = TestBed.createComponent(TicketCommentUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    ticketCommentFormService = TestBed.inject(TicketCommentFormService);
    ticketCommentService = TestBed.inject(TicketCommentService);
    userProfileService = TestBed.inject(UserProfileService);
    ticketService = TestBed.inject(TicketService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const ticketComment: ITicketComment = { id: 17349 };
      const author: IUserProfile = { id: 22058 };
      ticketComment.author = author;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [author];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketComment });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Ticket query and add missing value', () => {
      const ticketComment: ITicketComment = { id: 17349 };
      const ticket: ITicket = { id: 29380 };
      ticketComment.ticket = ticket;

      const ticketCollection: ITicket[] = [{ id: 29380 }];
      vitest.spyOn(ticketService, 'query').mockReturnValue(of(new HttpResponse({ body: ticketCollection })));
      const additionalTickets = [ticket];
      const expectedCollection: ITicket[] = [...additionalTickets, ...ticketCollection];
      vitest.spyOn(ticketService, 'addTicketToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ticketComment });
      comp.ngOnInit();

      expect(ticketService.query).toHaveBeenCalled();
      expect(ticketService.addTicketToCollectionIfMissing).toHaveBeenCalledWith(
        ticketCollection,
        ...additionalTickets.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.ticketsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const ticketComment: ITicketComment = { id: 17349 };
      const author: IUserProfile = { id: 22058 };
      ticketComment.author = author;
      const ticket: ITicket = { id: 29380 };
      ticketComment.ticket = ticket;

      activatedRoute.data = of({ ticketComment });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(author);
      expect(comp.ticketsSharedCollection()).toContainEqual(ticket);
      expect(comp.ticketComment).toEqual(ticketComment);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITicketComment>();
      const ticketComment = { id: 19527 };
      vitest.spyOn(ticketCommentFormService, 'getTicketComment').mockReturnValue(ticketComment);
      vitest.spyOn(ticketCommentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketComment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(ticketComment);
      saveSubject.complete();

      // THEN
      expect(ticketCommentFormService.getTicketComment).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(ticketCommentService.update).toHaveBeenCalledWith(expect.objectContaining(ticketComment));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITicketComment>();
      const ticketComment = { id: 19527 };
      vitest.spyOn(ticketCommentFormService, 'getTicketComment').mockReturnValue({ id: null });
      vitest.spyOn(ticketCommentService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketComment: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(ticketComment);
      saveSubject.complete();

      // THEN
      expect(ticketCommentFormService.getTicketComment).toHaveBeenCalled();
      expect(ticketCommentService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITicketComment>();
      const ticketComment = { id: 19527 };
      vitest.spyOn(ticketCommentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ticketComment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(ticketCommentService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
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
