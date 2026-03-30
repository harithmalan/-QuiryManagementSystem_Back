import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import SlaConfigurationResolve from './route/sla-configuration-routing-resolve.service';

const slaConfigurationRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/sla-configuration').then(m => m.SlaConfiguration),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/sla-configuration-detail').then(m => m.SlaConfigurationDetail),
    resolve: {
      slaConfiguration: SlaConfigurationResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/sla-configuration-update').then(m => m.SlaConfigurationUpdate),
    resolve: {
      slaConfiguration: SlaConfigurationResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/sla-configuration-update').then(m => m.SlaConfigurationUpdate),
    resolve: {
      slaConfiguration: SlaConfigurationResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default slaConfigurationRoute;
