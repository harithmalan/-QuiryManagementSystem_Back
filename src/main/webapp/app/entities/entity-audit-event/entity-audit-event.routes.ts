import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EntityAuditEventResolve from './route/entity-audit-event-routing-resolve.service';

const entityAuditEventRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/entity-audit-event').then(m => m.EntityAuditEvent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/entity-audit-event-detail').then(m => m.EntityAuditEventDetail),
    resolve: {
      entityAuditEvent: EntityAuditEventResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/entity-audit-event-update').then(m => m.EntityAuditEventUpdate),
    resolve: {
      entityAuditEvent: EntityAuditEventResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/entity-audit-event-update').then(m => m.EntityAuditEventUpdate),
    resolve: {
      entityAuditEvent: EntityAuditEventResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default entityAuditEventRoute;
