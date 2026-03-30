import dayjs from 'dayjs/esm';

import { INotification, NewNotification } from './notification.model';

export const sampleWithRequiredData: INotification = {
  id: 10110,
  type: 'SLA_BREACH',
  message: '../fake-data/blob/hipster.txt',
  isRead: true,
  sentAt: dayjs('2026-03-29T22:19'),
};

export const sampleWithPartialData: INotification = {
  id: 24804,
  type: 'TICKET_CREATED',
  message: '../fake-data/blob/hipster.txt',
  isRead: false,
  sentAt: dayjs('2026-03-29T11:09'),
};

export const sampleWithFullData: INotification = {
  id: 5787,
  type: 'TICKET_ESCALATED',
  message: '../fake-data/blob/hipster.txt',
  isRead: false,
  sentAt: dayjs('2026-03-30T09:04'),
  readAt: dayjs('2026-03-30T10:05'),
};

export const sampleWithNewData: NewNotification = {
  type: 'TICKET_CLOSED',
  message: '../fake-data/blob/hipster.txt',
  isRead: false,
  sentAt: dayjs('2026-03-30T08:02'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
