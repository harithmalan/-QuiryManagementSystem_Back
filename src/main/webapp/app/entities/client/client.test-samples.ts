import dayjs from 'dayjs/esm';

import { IClient, NewClient } from './client.model';

export const sampleWithRequiredData: IClient = {
  id: 16289,
  companyName: 'save colour yippee',
  contactEmail: 'including seriously coordination',
  warrantyStart: dayjs('2026-03-30'),
  warrantyEnd: dayjs('2026-03-30'),
  status: 'INACTIVE',
};

export const sampleWithPartialData: IClient = {
  id: 12862,
  companyName: 'next truly harvest',
  contactEmail: 'dimly',
  contactPhone: 'finally',
  address: '../fake-data/blob/hipster.txt',
  warrantyStart: dayjs('2026-03-30'),
  warrantyEnd: dayjs('2026-03-29'),
  supportStart: dayjs('2026-03-29'),
  supportEnd: dayjs('2026-03-29'),
  status: 'ACTIVE',
  notes: '../fake-data/blob/hipster.txt',
};

export const sampleWithFullData: IClient = {
  id: 31496,
  companyName: 'boohoo shipper soggy',
  contactEmail: 'that consequently',
  contactPhone: 'beret',
  address: '../fake-data/blob/hipster.txt',
  warrantyStart: dayjs('2026-03-30'),
  warrantyEnd: dayjs('2026-03-30'),
  supportStart: dayjs('2026-03-30'),
  supportEnd: dayjs('2026-03-30'),
  status: 'INACTIVE',
  notes: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewClient = {
  companyName: 'seemingly excepting',
  contactEmail: 'jagged variable',
  warrantyStart: dayjs('2026-03-30'),
  warrantyEnd: dayjs('2026-03-30'),
  status: 'ACTIVE',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
