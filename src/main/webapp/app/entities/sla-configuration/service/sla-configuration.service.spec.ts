import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ISlaConfiguration } from '../sla-configuration.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../sla-configuration.test-samples';

import { SlaConfigurationService } from './sla-configuration.service';

const requireRestSample: ISlaConfiguration = {
  ...sampleWithRequiredData,
};

describe('SlaConfiguration Service', () => {
  let service: SlaConfigurationService;
  let httpMock: HttpTestingController;
  let expectedResult: ISlaConfiguration | ISlaConfiguration[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(SlaConfigurationService);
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

    it('should create a SlaConfiguration', () => {
      const slaConfiguration = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(slaConfiguration).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a SlaConfiguration', () => {
      const slaConfiguration = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(slaConfiguration).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a SlaConfiguration', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of SlaConfiguration', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a SlaConfiguration', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    it('should handle exceptions for searching a SlaConfiguration', () => {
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

    describe('addSlaConfigurationToCollectionIfMissing', () => {
      it('should add a SlaConfiguration to an empty array', () => {
        const slaConfiguration: ISlaConfiguration = sampleWithRequiredData;
        expectedResult = service.addSlaConfigurationToCollectionIfMissing([], slaConfiguration);
        expect(expectedResult).toEqual([slaConfiguration]);
      });

      it('should not add a SlaConfiguration to an array that contains it', () => {
        const slaConfiguration: ISlaConfiguration = sampleWithRequiredData;
        const slaConfigurationCollection: ISlaConfiguration[] = [
          {
            ...slaConfiguration,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSlaConfigurationToCollectionIfMissing(slaConfigurationCollection, slaConfiguration);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a SlaConfiguration to an array that doesn't contain it", () => {
        const slaConfiguration: ISlaConfiguration = sampleWithRequiredData;
        const slaConfigurationCollection: ISlaConfiguration[] = [sampleWithPartialData];
        expectedResult = service.addSlaConfigurationToCollectionIfMissing(slaConfigurationCollection, slaConfiguration);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(slaConfiguration);
      });

      it('should add only unique SlaConfiguration to an array', () => {
        const slaConfigurationArray: ISlaConfiguration[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const slaConfigurationCollection: ISlaConfiguration[] = [sampleWithRequiredData];
        expectedResult = service.addSlaConfigurationToCollectionIfMissing(slaConfigurationCollection, ...slaConfigurationArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const slaConfiguration: ISlaConfiguration = sampleWithRequiredData;
        const slaConfiguration2: ISlaConfiguration = sampleWithPartialData;
        expectedResult = service.addSlaConfigurationToCollectionIfMissing([], slaConfiguration, slaConfiguration2);
        expect(expectedResult).toEqual([slaConfiguration, slaConfiguration2]);
      });

      it('should accept null and undefined values', () => {
        const slaConfiguration: ISlaConfiguration = sampleWithRequiredData;
        expectedResult = service.addSlaConfigurationToCollectionIfMissing([], null, slaConfiguration, undefined);
        expect(expectedResult).toEqual([slaConfiguration]);
      });

      it('should return initial array if no SlaConfiguration is added', () => {
        const slaConfigurationCollection: ISlaConfiguration[] = [sampleWithRequiredData];
        expectedResult = service.addSlaConfigurationToCollectionIfMissing(slaConfigurationCollection, undefined, null);
        expect(expectedResult).toEqual(slaConfigurationCollection);
      });
    });

    describe('compareSlaConfiguration', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSlaConfiguration(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 2841 };
        const entity2 = null;

        const compareResult1 = service.compareSlaConfiguration(entity1, entity2);
        const compareResult2 = service.compareSlaConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 2841 };
        const entity2 = { id: 17698 };

        const compareResult1 = service.compareSlaConfiguration(entity1, entity2);
        const compareResult2 = service.compareSlaConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 2841 };
        const entity2 = { id: 2841 };

        const compareResult1 = service.compareSlaConfiguration(entity1, entity2);
        const compareResult2 = service.compareSlaConfiguration(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
