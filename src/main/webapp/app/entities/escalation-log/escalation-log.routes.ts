import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EscalationLogResolve from './route/escalation-log-routing-resolve.service';

const escalationLogRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/escalation-log').then(m => m.EscalationLog),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/escalation-log-detail').then(m => m.EscalationLogDetail),
    resolve: {
      escalationLog: EscalationLogResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/escalation-log-update').then(m => m.EscalationLogUpdate),
    resolve: {
      escalationLog: EscalationLogResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/escalation-log-update').then(m => m.EscalationLogUpdate),
    resolve: {
      escalationLog: EscalationLogResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default escalationLogRoute;
