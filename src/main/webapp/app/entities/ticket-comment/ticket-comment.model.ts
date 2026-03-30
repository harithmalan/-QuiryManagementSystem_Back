import { ITicket } from 'app/entities/ticket/ticket.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ITicketComment {
  id: number;
  content?: string | null;
  isInternal?: boolean | null;
  author?: Pick<IUserProfile, 'id' | 'email'> | null;
  ticket?: Pick<ITicket, 'id' | 'ticketNumber'> | null;
}

export type NewTicketComment = Omit<ITicketComment, 'id'> & { id: null };
