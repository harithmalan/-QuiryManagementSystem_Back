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
import { IEscalationLog } from '../escalation-log.model';
import { EscalationLogService } from '../service/escalation-log.service';

import { EscalationLogFormService } from './escalation-log-form.service';
import { EscalationLogUpdate } from './escalation-log-update';

describe('EscalationLog Management Update Component', () => {
  let comp: EscalationLogUpdate;
  let fixture: ComponentFixture<EscalationLogUpdate>;
  let activatedRoute: ActivatedRoute;
  let escalationLogFormService: EscalationLogFormService;
  let escalationLogService: EscalationLogService;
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

    fixture = TestBed.createComponent(EscalationLogUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    escalationLogFormService = TestBed.inject(EscalationLogFormService);
    escalationLogService = TestBed.inject(EscalationLogService);
    userProfileService = TestBed.inject(UserProfileService);
    ticketService = TestBed.inject(TicketService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const escalationLog: IEscalationLog = { id: 17012 };
      const escalatedBy: IUserProfile = { id: 22058 };
      escalationLog.escalatedBy = escalatedBy;
      const assignedTo: IUserProfile = { id: 22058 };
      escalationLog.assignedTo = assignedTo;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [escalatedBy, assignedTo];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ escalationLog });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Ticket query and add missing value', () => {
      const escalationLog: IEscalationLog = { id: 17012 };
      const ticket: ITicket = { id: 29380 };
      escalationLog.ticket = ticket;

      const ticketCollection: ITicket[] = [{ id: 29380 }];
      vitest.spyOn(ticketService, 'query').mockReturnValue(of(new HttpResponse({ body: ticketCollection })));
      const additionalTickets = [ticket];
      const expectedCollection: ITicket[] = [...additionalTickets, ...ticketCollection];
      vitest.spyOn(ticketService, 'addTicketToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ escalationLog });
      comp.ngOnInit();

      expect(ticketService.query).toHaveBeenCalled();
      expect(ticketService.addTicketToCollectionIfMissing).toHaveBeenCalledWith(
        ticketCollection,
        ...additionalTickets.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.ticketsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const escalationLog: IEscalationLog = { id: 17012 };
      const escalatedBy: IUserProfile = { id: 22058 };
      escalationLog.escalatedBy = escalatedBy;
      const assignedTo: IUserProfile = { id: 22058 };
      escalationLog.assignedTo = assignedTo;
      const ticket: ITicket = { id: 29380 };
      escalationLog.ticket = ticket;

      activatedRoute.data = of({ escalationLog });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(escalatedBy);
      expect(comp.userProfilesSharedCollection()).toContainEqual(assignedTo);
      expect(comp.ticketsSharedCollection()).toContainEqual(ticket);
      expect(comp.escalationLog).toEqual(escalationLog);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEscalationLog>();
      const escalationLog = { id: 10786 };
      vitest.spyOn(escalationLogFormService, 'getEscalationLog').mockReturnValue(escalationLog);
      vitest.spyOn(escalationLogService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ escalationLog });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(escalationLog);
      saveSubject.complete();

      // THEN
      expect(escalationLogFormService.getEscalationLog).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(escalationLogService.update).toHaveBeenCalledWith(expect.objectContaining(escalationLog));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEscalationLog>();
      const escalationLog = { id: 10786 };
      vitest.spyOn(escalationLogFormService, 'getEscalationLog').mockReturnValue({ id: null });
      vitest.spyOn(escalationLogService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ escalationLog: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(escalationLog);
      saveSubject.complete();

      // THEN
      expect(escalationLogFormService.getEscalationLog).toHaveBeenCalled();
      expect(escalationLogService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEscalationLog>();
      const escalationLog = { id: 10786 };
      vitest.spyOn(escalationLogService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ escalationLog });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(escalationLogService.update).toHaveBeenCalled();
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
