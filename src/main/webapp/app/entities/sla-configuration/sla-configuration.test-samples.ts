import { ISlaConfiguration, NewSlaConfiguration } from './sla-configuration.model';

export const sampleWithRequiredData: ISlaConfiguration = {
  id: 22160,
  priority: 'CRITICAL',
  responseHours: 24627,
  resolutionHours: 14448,
  isActive: false,
};

export const sampleWithPartialData: ISlaConfiguration = {
  id: 19687,
  priority: 'HIGH',
  responseHours: 30393,
  resolutionHours: 19471,
  isActive: false,
};

export const sampleWithFullData: ISlaConfiguration = {
  id: 7944,
  priority: 'LOW',
  responseHours: 7747,
  resolutionHours: 17867,
  isActive: false,
};

export const sampleWithNewData: NewSlaConfiguration = {
  priority: undefined,
  responseHours: 4083,
  resolutionHours: 28674,
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
