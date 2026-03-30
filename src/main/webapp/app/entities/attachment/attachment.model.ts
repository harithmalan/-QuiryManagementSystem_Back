import { AttachmentSource } from 'app/entities/enumerations/attachment-source.model';
import { ITicket } from 'app/entities/ticket/ticket.model';
import { ITicketComment } from 'app/entities/ticket-comment/ticket-comment.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface IAttachment {
  id: number;
  fileName?: string | null;
  fileType?: string | null;
  fileSizeKb?: number | null;
  filePath?: string | null;
  source?: keyof typeof AttachmentSource | null;
  comment?: Pick<ITicketComment, 'id'> | null;
  uploadedBy?: Pick<IUserProfile, 'id' | 'email'> | null;
  ticket?: Pick<ITicket, 'id' | 'ticketNumber'> | null;
}

export type NewAttachment = Omit<IAttachment, 'id'> & { id: null };
