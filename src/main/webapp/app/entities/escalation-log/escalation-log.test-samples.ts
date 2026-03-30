import dayjs from 'dayjs/esm';

import { IEscalationLog, NewEscalationLog } from './escalation-log.model';

export const sampleWithRequiredData: IEscalationLog = {
  id: 19039,
  fromLevel: 'LEVEL_3',
  toLevel: 'LEVEL_2',
  reason: 'CLIENT_REQUEST',
  escalatedAt: dayjs('2026-03-29T19:31'),
};

export const sampleWithPartialData: IEscalationLog = {
  id: 17592,
  fromLevel: 'LEVEL_3',
  toLevel: 'LEVEL_1',
  reason: 'CRITICAL_IMPACT',
  details: '../fake-data/blob/hipster.txt',
  escalatedAt: dayjs('2026-03-29T14:47'),
};

export const sampleWithFullData: IEscalationLog = {
  id: 26714,
  fromLevel: 'LEVEL_3',
  toLevel: 'LEVEL_2',
  reason: 'CLIENT_REQUEST',
  details: '../fake-data/blob/hipster.txt',
  escalatedAt: dayjs('2026-03-29T13:46'),
};

export const sampleWithNewData: NewEscalationLog = {
  fromLevel: 'LEVEL_2',
  toLevel: 'LEVEL_3',
  reason: 'CLIENT_REQUEST',
  escalatedAt: dayjs('2026-03-29T15:56'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
