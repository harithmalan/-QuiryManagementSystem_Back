import { ITicketComment, NewTicketComment } from './ticket-comment.model';

export const sampleWithRequiredData: ITicketComment = {
  id: 26734,
  content: '../fake-data/blob/hipster.txt',
  isInternal: false,
};

export const sampleWithPartialData: ITicketComment = {
  id: 21205,
  content: '../fake-data/blob/hipster.txt',
  isInternal: true,
};

export const sampleWithFullData: ITicketComment = {
  id: 1572,
  content: '../fake-data/blob/hipster.txt',
  isInternal: false,
};

export const sampleWithNewData: NewTicketComment = {
  content: '../fake-data/blob/hipster.txt',
  isInternal: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
