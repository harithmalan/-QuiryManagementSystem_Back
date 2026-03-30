import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { SlaConfigurationService } from '../service/sla-configuration.service';
import { ISlaConfiguration } from '../sla-configuration.model';

import { SlaConfigurationFormService } from './sla-configuration-form.service';
import { SlaConfigurationUpdate } from './sla-configuration-update';

describe('SlaConfiguration Management Update Component', () => {
  let comp: SlaConfigurationUpdate;
  let fixture: ComponentFixture<SlaConfigurationUpdate>;
  let activatedRoute: ActivatedRoute;
  let slaConfigurationFormService: SlaConfigurationFormService;
  let slaConfigurationService: SlaConfigurationService;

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

    fixture = TestBed.createComponent(SlaConfigurationUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    slaConfigurationFormService = TestBed.inject(SlaConfigurationFormService);
    slaConfigurationService = TestBed.inject(SlaConfigurationService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const slaConfiguration: ISlaConfiguration = { id: 17698 };

      activatedRoute.data = of({ slaConfiguration });
      comp.ngOnInit();

      expect(comp.slaConfiguration).toEqual(slaConfiguration);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISlaConfiguration>();
      const slaConfiguration = { id: 2841 };
      vitest.spyOn(slaConfigurationFormService, 'getSlaConfiguration').mockReturnValue(slaConfiguration);
      vitest.spyOn(slaConfigurationService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ slaConfiguration });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(slaConfiguration);
      saveSubject.complete();

      // THEN
      expect(slaConfigurationFormService.getSlaConfiguration).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(slaConfigurationService.update).toHaveBeenCalledWith(expect.objectContaining(slaConfiguration));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISlaConfiguration>();
      const slaConfiguration = { id: 2841 };
      vitest.spyOn(slaConfigurationFormService, 'getSlaConfiguration').mockReturnValue({ id: null });
      vitest.spyOn(slaConfigurationService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ slaConfiguration: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(slaConfiguration);
      saveSubject.complete();

      // THEN
      expect(slaConfigurationFormService.getSlaConfiguration).toHaveBeenCalled();
      expect(slaConfigurationService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ISlaConfiguration>();
      const slaConfiguration = { id: 2841 };
      vitest.spyOn(slaConfigurationService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ slaConfiguration });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(slaConfigurationService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
