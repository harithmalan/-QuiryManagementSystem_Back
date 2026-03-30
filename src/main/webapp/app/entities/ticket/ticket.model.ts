import dayjs from 'dayjs/esm';

import { IClient } from 'app/entities/client/client.model';
import { InquiryLevel } from 'app/entities/enumerations/inquiry-level.model';
import { TicketCategory } from 'app/entities/enumerations/ticket-category.model';
import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';
import { TicketStatus } from 'app/entities/enumerations/ticket-status.model';
import { IProject } from 'app/entities/project/project.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ITicket {
  id: number;
  ticketNumber?: string | null;
  title?: string | null;
  description?: string | null;
  category?: keyof typeof TicketCategory | null;
  priority?: keyof typeof TicketPriority | null;
  status?: keyof typeof TicketStatus | null;
  inquiryLevel?: keyof typeof InquiryLevel | null;
  slaDeadline?: dayjs.Dayjs | null;
  resolvedAt?: dayjs.Dayjs | null;
  closedAt?: dayjs.Dayjs | null;
  resolutionDetails?: string | null;
  clientConfirmed?: boolean | null;
  reopenReason?: string | null;
  project?: Pick<IProject, 'id' | 'projectName'> | null;
  client?: Pick<IClient, 'id' | 'companyName'> | null;
  createdBy?: Pick<IUserProfile, 'id' | 'email'> | null;
  assignedTo?: Pick<IUserProfile, 'id' | 'email'> | null;
}

export type NewTicket = Omit<ITicket, 'id'> & { id: null };
