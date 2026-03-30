import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEntityAuditEvent } from '../entity-audit-event.model';
import { EntityAuditEventService } from '../service/entity-audit-event.service';

import { EntityAuditEventFormService } from './entity-audit-event-form.service';
import { EntityAuditEventUpdate } from './entity-audit-event-update';

describe('EntityAuditEvent Management Update Component', () => {
  let comp: EntityAuditEventUpdate;
  let fixture: ComponentFixture<EntityAuditEventUpdate>;
  let activatedRoute: ActivatedRoute;
  let entityAuditEventFormService: EntityAuditEventFormService;
  let entityAuditEventService: EntityAuditEventService;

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

    fixture = TestBed.createComponent(EntityAuditEventUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    entityAuditEventFormService = TestBed.inject(EntityAuditEventFormService);
    entityAuditEventService = TestBed.inject(EntityAuditEventService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const entityAuditEvent: IEntityAuditEvent = { id: 9281 };

      activatedRoute.data = of({ entityAuditEvent });
      comp.ngOnInit();

      expect(comp.entityAuditEvent).toEqual(entityAuditEvent);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEntityAuditEvent>();
      const entityAuditEvent = { id: 843 };
      vitest.spyOn(entityAuditEventFormService, 'getEntityAuditEvent').mockReturnValue(entityAuditEvent);
      vitest.spyOn(entityAuditEventService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entityAuditEvent });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(entityAuditEvent);
      saveSubject.complete();

      // THEN
      expect(entityAuditEventFormService.getEntityAuditEvent).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(entityAuditEventService.update).toHaveBeenCalledWith(expect.objectContaining(entityAuditEvent));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEntityAuditEvent>();
      const entityAuditEvent = { id: 843 };
      vitest.spyOn(entityAuditEventFormService, 'getEntityAuditEvent').mockReturnValue({ id: null });
      vitest.spyOn(entityAuditEventService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entityAuditEvent: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(entityAuditEvent);
      saveSubject.complete();

      // THEN
      expect(entityAuditEventFormService.getEntityAuditEvent).toHaveBeenCalled();
      expect(entityAuditEventService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEntityAuditEvent>();
      const entityAuditEvent = { id: 843 };
      vitest.spyOn(entityAuditEventService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ entityAuditEvent });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(entityAuditEventService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
