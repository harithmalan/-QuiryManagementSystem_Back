import dayjs from 'dayjs/esm';

import { EscalationReason } from 'app/entities/enumerations/escalation-reason.model';
import { InquiryLevel } from 'app/entities/enumerations/inquiry-level.model';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface IEscalationLog {
  id: number;
  fromLevel?: keyof typeof InquiryLevel | null;
  toLevel?: keyof typeof InquiryLevel | null;
  reason?: keyof typeof EscalationReason | null;
  details?: string | null;
  escalatedAt?: dayjs.Dayjs | null;
  escalatedBy?: Pick<IUserProfile, 'id' | 'email'> | null;
  assignedTo?: Pick<IUserProfile, 'id' | 'email'> | null;
  ticket?: Pick<ITicket, 'id' | 'ticketNumber'> | null;
}

export type NewEscalationLog = Omit<IEscalationLog, 'id'> & { id: null };
