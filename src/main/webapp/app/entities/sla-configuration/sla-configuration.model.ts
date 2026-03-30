import { TicketPriority } from 'app/entities/enumerations/ticket-priority.model';

export interface ISlaConfiguration {
  id: number;
  priority?: keyof typeof TicketPriority | null;
  responseHours?: number | null;
  resolutionHours?: number | null;
  isActive?: boolean | null;
}

export type NewSlaConfiguration = Omit<ISlaConfiguration, 'id'> & { id: null };
