import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, asapScheduler, map, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { IClient, NewClient } from '../client.model';

export type PartialUpdateClient = Partial<IClient> & Pick<IClient, 'id'>;

type RestOf<T extends IClient | NewClient> = Omit<T, 'warrantyStart' | 'warrantyEnd' | 'supportStart' | 'supportEnd'> & {
  warrantyStart?: string | null;
  warrantyEnd?: string | null;
  supportStart?: string | null;
  supportEnd?: string | null;
};

export type RestClient = RestOf<IClient>;

export type NewRestClient = RestOf<NewClient>;

export type PartialUpdateRestClient = RestOf<PartialUpdateClient>;

@Injectable()
export class ClientsService {
  readonly clientsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly clientsResource = httpResource<RestClient[]>(() => {
    const params = this.clientsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of client that have been fetched. It is updated when the clientsResource emits a new value.
   * In case of error while fetching the clients, the signal is set to an empty array.
   */
  readonly clients = computed(() =>
    (this.clientsResource.hasValue() ? this.clientsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/clients');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/clients/_search');

  protected convertValueFromServer(restClient: RestClient): IClient {
    return {
      ...restClient,
      warrantyStart: restClient.warrantyStart ? dayjs(restClient.warrantyStart) : undefined,
      warrantyEnd: restClient.warrantyEnd ? dayjs(restClient.warrantyEnd) : undefined,
      supportStart: restClient.supportStart ? dayjs(restClient.supportStart) : undefined,
      supportEnd: restClient.supportEnd ? dayjs(restClient.supportEnd) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class ClientService extends ClientsService {
  protected readonly http = inject(HttpClient);

  create(client: NewClient): Observable<IClient> {
    const copy = this.convertValueFromClient(client);
    return this.http.post<RestClient>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(client: IClient): Observable<IClient> {
    const copy = this.convertValueFromClient(client);
    return this.http
      .put<RestClient>(`${this.resourceUrl}/${encodeURIComponent(this.getClientIdentifier(client))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(client: PartialUpdateClient): Observable<IClient> {
    const copy = this.convertValueFromClient(client);
    return this.http
      .patch<RestClient>(`${this.resourceUrl}/${encodeURIComponent(this.getClientIdentifier(client))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IClient> {
    return this.http.get<RestClient>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IClient[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestClient[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<IClient[]> {
    const options = createRequestOption(req);
    return this.http.get<RestClient[]>(this.resourceSearchUrl, { params: options }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),
      catchError(() => scheduled([], asapScheduler)),
    );
  }

  getClientIdentifier(client: Pick<IClient, 'id'>): number {
    return client.id;
  }

  compareClient(o1: Pick<IClient, 'id'> | null, o2: Pick<IClient, 'id'> | null): boolean {
    return o1 && o2 ? this.getClientIdentifier(o1) === this.getClientIdentifier(o2) : o1 === o2;
  }

  addClientToCollectionIfMissing<Type extends Pick<IClient, 'id'>>(
    clientCollection: Type[],
    ...clientsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const clients: Type[] = clientsToCheck.filter(isPresent);
    if (clients.length > 0) {
      const clientCollectionIdentifiers = clientCollection.map(clientItem => this.getClientIdentifier(clientItem));
      const clientsToAdd = clients.filter(clientItem => {
        const clientIdentifier = this.getClientIdentifier(clientItem);
        if (clientCollectionIdentifiers.includes(clientIdentifier)) {
          return false;
        }
        clientCollectionIdentifiers.push(clientIdentifier);
        return true;
      });
      return [...clientsToAdd, ...clientCollection];
    }
    return clientCollection;
  }

  protected convertValueFromClient<T extends IClient | NewClient | PartialUpdateClient>(client: T): RestOf<T> {
    return {
      ...client,
      warrantyStart: client.warrantyStart?.format(DATE_FORMAT) ?? null,
      warrantyEnd: client.warrantyEnd?.format(DATE_FORMAT) ?? null,
      supportStart: client.supportStart?.format(DATE_FORMAT) ?? null,
      supportEnd: client.supportEnd?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestClient): IClient {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestClient[]): IClient[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
