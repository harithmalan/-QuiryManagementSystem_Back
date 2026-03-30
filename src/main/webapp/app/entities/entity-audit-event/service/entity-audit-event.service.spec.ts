import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IEntityAuditEvent } from '../entity-audit-event.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../entity-audit-event.test-samples';

import { EntityAuditEventService, RestEntityAuditEvent } from './entity-audit-event.service';

const requireRestSample: RestEntityAuditEvent = {
  ...sampleWithRequiredData,
  modifiedDate: sampleWithRequiredData.modifiedDate?.toJSON(),
};

describe('EntityAuditEvent Service', () => {
  let service: EntityAuditEventService;
  let httpMock: HttpTestingController;
  let expectedResult: IEntityAuditEvent | IEntityAuditEvent[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(EntityAuditEventService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a EntityAuditEvent', () => {
      const entityAuditEvent = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(entityAuditEvent).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a EntityAuditEvent', () => {
      const entityAuditEvent = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(entityAuditEvent).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a EntityAuditEvent', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of EntityAuditEvent', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a EntityAuditEvent', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    it('should handle exceptions for searching a EntityAuditEvent', () => {
      const queryObject: any = {
        page: 0,
        size: 20,
        query: '',
        sort: [],
      };
      service.search(queryObject).subscribe(() => expectedResult);

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(null, { status: 500, statusText: 'Internal Server Error' });
      expect(expectedResult).toBe(null);
    });

    describe('addEntityAuditEventToCollectionIfMissing', () => {
      it('should add a EntityAuditEvent to an empty array', () => {
        const entityAuditEvent: IEntityAuditEvent = sampleWithRequiredData;
        expectedResult = service.addEntityAuditEventToCollectionIfMissing([], entityAuditEvent);
        expect(expectedResult).toEqual([entityAuditEvent]);
      });

      it('should not add a EntityAuditEvent to an array that contains it', () => {
        const entityAuditEvent: IEntityAuditEvent = sampleWithRequiredData;
        const entityAuditEventCollection: IEntityAuditEvent[] = [
          {
            ...entityAuditEvent,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addEntityAuditEventToCollectionIfMissing(entityAuditEventCollection, entityAuditEvent);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a EntityAuditEvent to an array that doesn't contain it", () => {
        const entityAuditEvent: IEntityAuditEvent = sampleWithRequiredData;
        const entityAuditEventCollection: IEntityAuditEvent[] = [sampleWithPartialData];
        expectedResult = service.addEntityAuditEventToCollectionIfMissing(entityAuditEventCollection, entityAuditEvent);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(entityAuditEvent);
      });

      it('should add only unique EntityAuditEvent to an array', () => {
        const entityAuditEventArray: IEntityAuditEvent[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const entityAuditEventCollection: IEntityAuditEvent[] = [sampleWithRequiredData];
        expectedResult = service.addEntityAuditEventToCollectionIfMissing(entityAuditEventCollection, ...entityAuditEventArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const entityAuditEvent: IEntityAuditEvent = sampleWithRequiredData;
        const entityAuditEvent2: IEntityAuditEvent = sampleWithPartialData;
        expectedResult = service.addEntityAuditEventToCollectionIfMissing([], entityAuditEvent, entityAuditEvent2);
        expect(expectedResult).toEqual([entityAuditEvent, entityAuditEvent2]);
      });

      it('should accept null and undefined values', () => {
        const entityAuditEvent: IEntityAuditEvent = sampleWithRequiredData;
        expectedResult = service.addEntityAuditEventToCollectionIfMissing([], null, entityAuditEvent, undefined);
        expect(expectedResult).toEqual([entityAuditEvent]);
      });

      it('should return initial array if no EntityAuditEvent is added', () => {
        const entityAuditEventCollection: IEntityAuditEvent[] = [sampleWithRequiredData];
        expectedResult = service.addEntityAuditEventToCollectionIfMissing(entityAuditEventCollection, undefined, null);
        expect(expectedResult).toEqual(entityAuditEventCollection);
      });
    });

    describe('compareEntityAuditEvent', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareEntityAuditEvent(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 843 };
        const entity2 = null;

        const compareResult1 = service.compareEntityAuditEvent(entity1, entity2);
        const compareResult2 = service.compareEntityAuditEvent(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 843 };
        const entity2 = { id: 9281 };

        const compareResult1 = service.compareEntityAuditEvent(entity1, entity2);
        const compareResult2 = service.compareEntityAuditEvent(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 843 };
        const entity2 = { id: 843 };

        const compareResult1 = service.compareEntityAuditEvent(entity1, entity2);
        const compareResult2 = service.compareEntityAuditEvent(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
