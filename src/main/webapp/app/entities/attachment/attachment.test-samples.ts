import { IAttachment, NewAttachment } from './attachment.model';

export const sampleWithRequiredData: IAttachment = {
  id: 15526,
  fileName: 'ouch',
  filePath: 'until unruly',
  source: 'COMMENT',
};

export const sampleWithPartialData: IAttachment = {
  id: 30064,
  fileName: 'gently foolishly',
  fileType: 'realistic neat formal',
  fileSizeKb: 21212,
  filePath: 'minus broadly',
  source: 'TICKET',
};

export const sampleWithFullData: IAttachment = {
  id: 21727,
  fileName: 'hierarchy ha editor',
  fileType: 'unless',
  fileSizeKb: 18607,
  filePath: 'uneven',
  source: 'TICKET',
};

export const sampleWithNewData: NewAttachment = {
  fileName: 'fatally responsibility',
  filePath: 'fully though deeply',
  source: 'TICKET',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
