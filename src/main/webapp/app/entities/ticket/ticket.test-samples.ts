import dayjs from 'dayjs/esm';

import { ITicket, NewTicket } from './ticket.model';

export const sampleWithRequiredData: ITicket = {
  id: 12568,
  ticketNumber: 'actual',
  title: 'until weakly broadcast',
  description: '../fake-data/blob/hipster.txt',
  category: 'USER_SUPPORT',
  priority: 'MEDIUM',
  status: 'UNDER_REVIEW',
  inquiryLevel: 'LEVEL_2',
};

export const sampleWithPartialData: ITicket = {
  id: 31444,
  ticketNumber: 'beside worth reassur',
  title: 'scuffle muddy rosemary',
  description: '../fake-data/blob/hipster.txt',
  category: 'DATA_ISSUE',
  priority: 'HIGH',
  status: 'ASSIGNED',
  inquiryLevel: 'LEVEL_3',
  slaDeadline: dayjs('2026-03-30T10:59'),
  closedAt: dayjs('2026-03-29T11:15'),
  resolutionDetails: '../fake-data/blob/hipster.txt',
  clientConfirmed: true,
};

export const sampleWithFullData: ITicket = {
  id: 14664,
  ticketNumber: 'although aboard',
  title: 'march at',
  description: '../fake-data/blob/hipster.txt',
  category: 'PERFORMANCE_ISSUE',
  priority: 'MEDIUM',
  status: 'IN_PROGRESS',
  inquiryLevel: 'LEVEL_2',
  slaDeadline: dayjs('2026-03-29T18:09'),
  resolvedAt: dayjs('2026-03-30T05:19'),
  closedAt: dayjs('2026-03-30T02:11'),
  resolutionDetails: '../fake-data/blob/hipster.txt',
  clientConfirmed: true,
  reopenReason: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewTicket = {
  ticketNumber: 'wee devoted',
  title: 'farm while',
  description: '../fake-data/blob/hipster.txt',
  category: 'USER_SUPPORT',
  priority: 'LOW',
  status: 'IN_PROGRESS',
  inquiryLevel: 'LEVEL_3',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
