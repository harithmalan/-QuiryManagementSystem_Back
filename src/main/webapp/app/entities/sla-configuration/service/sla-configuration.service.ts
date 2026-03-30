import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable, asapScheduler, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { ISlaConfiguration, NewSlaConfiguration } from '../sla-configuration.model';

export type PartialUpdateSlaConfiguration = Partial<ISlaConfiguration> & Pick<ISlaConfiguration, 'id'>;

@Injectable()
export class SlaConfigurationsService {
  readonly slaConfigurationsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly slaConfigurationsResource = httpResource<ISlaConfiguration[]>(() => {
    const params = this.slaConfigurationsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of slaConfiguration that have been fetched. It is updated when the slaConfigurationsResource emits a new value.
   * In case of error while fetching the slaConfigurations, the signal is set to an empty array.
   */
  readonly slaConfigurations = computed(() => (this.slaConfigurationsResource.hasValue() ? this.slaConfigurationsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/sla-configurations');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/sla-configurations/_search');
}

@Injectable({ providedIn: 'root' })
export class SlaConfigurationService extends SlaConfigurationsService {
  protected readonly http = inject(HttpClient);

  create(slaConfiguration: NewSlaConfiguration): Observable<ISlaConfiguration> {
    return this.http.post<ISlaConfiguration>(this.resourceUrl, slaConfiguration);
  }

  update(slaConfiguration: ISlaConfiguration): Observable<ISlaConfiguration> {
    return this.http.put<ISlaConfiguration>(
      `${this.resourceUrl}/${encodeURIComponent(this.getSlaConfigurationIdentifier(slaConfiguration))}`,
      slaConfiguration,
    );
  }

  partialUpdate(slaConfiguration: PartialUpdateSlaConfiguration): Observable<ISlaConfiguration> {
    return this.http.patch<ISlaConfiguration>(
      `${this.resourceUrl}/${encodeURIComponent(this.getSlaConfigurationIdentifier(slaConfiguration))}`,
      slaConfiguration,
    );
  }

  find(id: number): Observable<ISlaConfiguration> {
    return this.http.get<ISlaConfiguration>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ISlaConfiguration[]>> {
    const options = createRequestOption(req);
    return this.http.get<ISlaConfiguration[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<ISlaConfiguration[]> {
    const options = createRequestOption(req);
    return this.http
      .get<ISlaConfiguration[]>(this.resourceSearchUrl, { params: options })
      .pipe(catchError(() => scheduled([], asapScheduler)));
  }

  getSlaConfigurationIdentifier(slaConfiguration: Pick<ISlaConfiguration, 'id'>): number {
    return slaConfiguration.id;
  }

  compareSlaConfiguration(o1: Pick<ISlaConfiguration, 'id'> | null, o2: Pick<ISlaConfiguration, 'id'> | null): boolean {
    return o1 && o2 ? this.getSlaConfigurationIdentifier(o1) === this.getSlaConfigurationIdentifier(o2) : o1 === o2;
  }

  addSlaConfigurationToCollectionIfMissing<Type extends Pick<ISlaConfiguration, 'id'>>(
    slaConfigurationCollection: Type[],
    ...slaConfigurationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const slaConfigurations: Type[] = slaConfigurationsToCheck.filter(isPresent);
    if (slaConfigurations.length > 0) {
      const slaConfigurationCollectionIdentifiers = slaConfigurationCollection.map(slaConfigurationItem =>
        this.getSlaConfigurationIdentifier(slaConfigurationItem),
      );
      const slaConfigurationsToAdd = slaConfigurations.filter(slaConfigurationItem => {
        const slaConfigurationIdentifier = this.getSlaConfigurationIdentifier(slaConfigurationItem);
        if (slaConfigurationCollectionIdentifiers.includes(slaConfigurationIdentifier)) {
          return false;
        }
        slaConfigurationCollectionIdentifiers.push(slaConfigurationIdentifier);
        return true;
      });
      return [...slaConfigurationsToAdd, ...slaConfigurationCollection];
    }
    return slaConfigurationCollection;
  }
}
