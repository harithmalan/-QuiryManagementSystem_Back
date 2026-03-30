import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { ISlaConfiguration } from '../sla-configuration.model';

@Component({
  selector: 'jhi-sla-configuration-detail',
  templateUrl: './sla-configuration-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, TranslateDirective, TranslateModule, RouterLink],
})
export class SlaConfigurationDetail {
  readonly slaConfiguration = input<ISlaConfiguration | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
