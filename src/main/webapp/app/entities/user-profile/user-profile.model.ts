import { IClient } from 'app/entities/client/client.model';

export interface IUserProfile {
  id: number;
  keycloakId?: string | null;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  phone?: string | null;
  department?: string | null;
  jobTitle?: string | null;
  isActive?: boolean | null;
  client?: Pick<IClient, 'id' | 'companyName'> | null;
}

export type NewUserProfile = Omit<IUserProfile, 'id'> & { id: null };
