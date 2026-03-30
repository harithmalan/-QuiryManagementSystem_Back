import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'quieryMsApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'client',
    data: { pageTitle: 'quieryMsApp.client.home.title' },
    loadChildren: () => import('./client/client.routes'),
  },
  {
    path: 'project',
    data: { pageTitle: 'quieryMsApp.project.home.title' },
    loadChildren: () => import('./project/project.routes'),
  },
  {
    path: 'user-profile',
    data: { pageTitle: 'quieryMsApp.userProfile.home.title' },
    loadChildren: () => import('./user-profile/user-profile.routes'),
  },
  {
    path: 'ticket',
    data: { pageTitle: 'quieryMsApp.ticket.home.title' },
    loadChildren: () => import('./ticket/ticket.routes'),
  },
  {
    path: 'ticket-comment',
    data: { pageTitle: 'quieryMsApp.ticketComment.home.title' },
    loadChildren: () => import('./ticket-comment/ticket-comment.routes'),
  },
  {
    path: 'attachment',
    data: { pageTitle: 'quieryMsApp.attachment.home.title' },
    loadChildren: () => import('./attachment/attachment.routes'),
  },
  {
    path: 'escalation-log',
    data: { pageTitle: 'quieryMsApp.escalationLog.home.title' },
    loadChildren: () => import('./escalation-log/escalation-log.routes'),
  },
  {
    path: 'notification',
    data: { pageTitle: 'quieryMsApp.notification.home.title' },
    loadChildren: () => import('./notification/notification.routes'),
  },
  {
    path: 'sla-configuration',
    data: { pageTitle: 'quieryMsApp.slaConfiguration.home.title' },
    loadChildren: () => import('./sla-configuration/sla-configuration.routes'),
  },
  {
    path: 'entity-audit-event',
    data: { pageTitle: 'quieryMsApp.entityAuditEvent.home.title' },
    loadChildren: () => import('./entity-audit-event/entity-audit-event.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
