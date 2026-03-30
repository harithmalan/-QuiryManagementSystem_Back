import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IEscalationLog } from '../escalation-log.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../escalation-log.test-samples';

import { EscalationLogService, RestEscalationLog } from './escalation-log.service';

const requireRestSample: RestEscalationLog = {
  ...sampleWithRequiredData,
  escalatedAt: sampleWithRequiredData.escalatedAt?.toJSON(),
};

describe('EscalationLog Service', () => {
  let service: EscalationLogService;
  let httpMock: HttpTestingController;
  let expectedResult: IEscalationLog | IEscalationLog[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(EscalationLogService);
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

    it('should create a EscalationLog', () => {
      const escalationLog = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(escalationLog).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a EscalationLog', () => {
      const escalationLog = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(escalationLog).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a EscalationLog', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of EscalationLog', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a EscalationLog', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    it('should handle exceptions for searching a EscalationLog', () => {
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

    describe('addEscalationLogToCollectionIfMissing', () => {
      it('should add a EscalationLog to an empty array', () => {
        const escalationLog: IEscalationLog = sampleWithRequiredData;
        expectedResult = service.addEscalationLogToCollectionIfMissing([], escalationLog);
        expect(expectedResult).toEqual([escalationLog]);
      });

      it('should not add a EscalationLog to an array that contains it', () => {
        const escalationLog: IEscalationLog = sampleWithRequiredData;
        const escalationLogCollection: IEscalationLog[] = [
          {
            ...escalationLog,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addEscalationLogToCollectionIfMissing(escalationLogCollection, escalationLog);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a EscalationLog to an array that doesn't contain it", () => {
        const escalationLog: IEscalationLog = sampleWithRequiredData;
        const escalationLogCollection: IEscalationLog[] = [sampleWithPartialData];
        expectedResult = service.addEscalationLogToCollectionIfMissing(escalationLogCollection, escalationLog);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(escalationLog);
      });

      it('should add only unique EscalationLog to an array', () => {
        const escalationLogArray: IEscalationLog[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const escalationLogCollection: IEscalationLog[] = [sampleWithRequiredData];
        expectedResult = service.addEscalationLogToCollectionIfMissing(escalationLogCollection, ...escalationLogArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const escalationLog: IEscalationLog = sampleWithRequiredData;
        const escalationLog2: IEscalationLog = sampleWithPartialData;
        expectedResult = service.addEscalationLogToCollectionIfMissing([], escalationLog, escalationLog2);
        expect(expectedResult).toEqual([escalationLog, escalationLog2]);
      });

      it('should accept null and undefined values', () => {
        const escalationLog: IEscalationLog = sampleWithRequiredData;
        expectedResult = service.addEscalationLogToCollectionIfMissing([], null, escalationLog, undefined);
        expect(expectedResult).toEqual([escalationLog]);
      });

      it('should return initial array if no EscalationLog is added', () => {
        const escalationLogCollection: IEscalationLog[] = [sampleWithRequiredData];
        expectedResult = service.addEscalationLogToCollectionIfMissing(escalationLogCollection, undefined, null);
        expect(expectedResult).toEqual(escalationLogCollection);
      });
    });

    describe('compareEscalationLog', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareEscalationLog(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 10786 };
        const entity2 = null;

        const compareResult1 = service.compareEscalationLog(entity1, entity2);
        const compareResult2 = service.compareEscalationLog(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 10786 };
        const entity2 = { id: 17012 };

        const compareResult1 = service.compareEscalationLog(entity1, entity2);
        const compareResult2 = service.compareEscalationLog(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 10786 };
        const entity2 = { id: 10786 };

        const compareResult1 = service.compareEscalationLog(entity1, entity2);
        const compareResult2 = service.compareEscalationLog(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
