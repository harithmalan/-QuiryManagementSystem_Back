import dayjs from 'dayjs/esm';

export interface IEntityAuditEvent {
  id: number;
  entityId?: number | null;
  entityType?: string | null;
  action?: string | null;
  entityValue?: string | null;
  commitVersion?: number | null;
  modifiedBy?: string | null;
  modifiedDate?: dayjs.Dayjs | null;
}

export type NewEntityAuditEvent = Omit<IEntityAuditEvent, 'id'> & { id: null };
