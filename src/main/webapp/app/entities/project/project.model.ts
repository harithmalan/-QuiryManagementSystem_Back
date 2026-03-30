import dayjs from 'dayjs/esm';

import { IClient } from 'app/entities/client/client.model';

export interface IProject {
  id: number;
  projectName?: string | null;
  projectCode?: string | null;
  description?: string | null;
  startDate?: dayjs.Dayjs | null;
  goLiveDate?: dayjs.Dayjs | null;
  isActive?: boolean | null;
  client?: Pick<IClient, 'id' | 'companyName'> | null;
}

export type NewProject = Omit<IProject, 'id'> & { id: null };
