import dayjs from 'dayjs/esm';

import { NotificationType } from 'app/entities/enumerations/notification-type.model';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface INotification {
  id: number;
  type?: keyof typeof NotificationType | null;
  message?: string | null;
  isRead?: boolean | null;
  sentAt?: dayjs.Dayjs | null;
  readAt?: dayjs.Dayjs | null;
  recipient?: Pick<IUserProfile, 'id' | 'email'> | null;
  ticket?: Pick<ITicket, 'id' | 'ticketNumber'> | null;
}

export type NewNotification = Omit<INotification, 'id'> & { id: null };
