import dayjs from 'dayjs/esm';

import { IEntityAuditEvent, NewEntityAuditEvent } from './entity-audit-event.model';

export const sampleWithRequiredData: IEntityAuditEvent = {
  id: 27200,
  entityId: 16404,
  entityType: 'even',
  action: 'um partially while',
  modifiedDate: dayjs('2026-03-30T10:17'),
};

export const sampleWithPartialData: IEntityAuditEvent = {
  id: 20581,
  entityId: 17122,
  entityType: 'aw astride',
  action: 'off overwork kissing',
  entityValue: '../fake-data/blob/hipster.txt',
  commitVersion: 21589,
  modifiedBy: 'dial unnaturally',
  modifiedDate: dayjs('2026-03-29T20:07'),
};

export const sampleWithFullData: IEntityAuditEvent = {
  id: 3426,
  entityId: 30030,
  entityType: 'quizzically',
  action: 'keel hydrolyze below',
  entityValue: '../fake-data/blob/hipster.txt',
  commitVersion: 3748,
  modifiedBy: 'badly shout and',
  modifiedDate: dayjs('2026-03-29T23:04'),
};

export const sampleWithNewData: NewEntityAuditEvent = {
  entityId: 25054,
  entityType: 'woot',
  action: 'plumber',
  modifiedDate: dayjs('2026-03-29T18:51'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
