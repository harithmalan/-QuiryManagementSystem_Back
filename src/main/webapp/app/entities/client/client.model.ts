import dayjs from 'dayjs/esm';

import { ClientStatus } from 'app/entities/enumerations/client-status.model';

export interface IClient {
  id: number;
  companyName?: string | null;
  contactEmail?: string | null;
  contactPhone?: string | null;
  address?: string | null;
  warrantyStart?: dayjs.Dayjs | null;
  warrantyEnd?: dayjs.Dayjs | null;
  supportStart?: dayjs.Dayjs | null;
  supportEnd?: dayjs.Dayjs | null;
  status?: keyof typeof ClientStatus | null;
  notes?: string | null;
}

export type NewClient = Omit<IClient, 'id'> & { id: null };
