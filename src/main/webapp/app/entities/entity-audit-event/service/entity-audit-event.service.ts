import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, asapScheduler, map, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { IEntityAuditEvent, NewEntityAuditEvent } from '../entity-audit-event.model';

export type PartialUpdateEntityAuditEvent = Partial<IEntityAuditEvent> & Pick<IEntityAuditEvent, 'id'>;

type RestOf<T extends IEntityAuditEvent | NewEntityAuditEvent> = Omit<T, 'modifiedDate'> & {
  modifiedDate?: string | null;
};

export type RestEntityAuditEvent = RestOf<IEntityAuditEvent>;

export type NewRestEntityAuditEvent = RestOf<NewEntityAuditEvent>;

export type PartialUpdateRestEntityAuditEvent = RestOf<PartialUpdateEntityAuditEvent>;

@Injectable()
export class EntityAuditEventsService {
  readonly entityAuditEventsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly entityAuditEventsResource = httpResource<RestEntityAuditEvent[]>(() => {
    const params = this.entityAuditEventsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of entityAuditEvent that have been fetched. It is updated when the entityAuditEventsResource emits a new value.
   * In case of error while fetching the entityAuditEvents, the signal is set to an empty array.
   */
  readonly entityAuditEvents = computed(() =>
    (this.entityAuditEventsResource.hasValue() ? this.entityAuditEventsResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/entity-audit-events');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/entity-audit-events/_search');

  protected convertValueFromServer(restEntityAuditEvent: RestEntityAuditEvent): IEntityAuditEvent {
    return {
      ...restEntityAuditEvent,
      modifiedDate: restEntityAuditEvent.modifiedDate ? dayjs(restEntityAuditEvent.modifiedDate) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class EntityAuditEventService extends EntityAuditEventsService {
  protected readonly http = inject(HttpClient);

  create(entityAuditEvent: NewEntityAuditEvent): Observable<IEntityAuditEvent> {
    const copy = this.convertValueFromClient(entityAuditEvent);
    return this.http.post<RestEntityAuditEvent>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(entityAuditEvent: IEntityAuditEvent): Observable<IEntityAuditEvent> {
    const copy = this.convertValueFromClient(entityAuditEvent);
    return this.http
      .put<RestEntityAuditEvent>(`${this.resourceUrl}/${encodeURIComponent(this.getEntityAuditEventIdentifier(entityAuditEvent))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(entityAuditEvent: PartialUpdateEntityAuditEvent): Observable<IEntityAuditEvent> {
    const copy = this.convertValueFromClient(entityAuditEvent);
    return this.http
      .patch<RestEntityAuditEvent>(`${this.resourceUrl}/${encodeURIComponent(this.getEntityAuditEventIdentifier(entityAuditEvent))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IEntityAuditEvent> {
    return this.http
      .get<RestEntityAuditEvent>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IEntityAuditEvent[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestEntityAuditEvent[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<IEntityAuditEvent[]> {
    const options = createRequestOption(req);
    return this.http.get<RestEntityAuditEvent[]>(this.resourceSearchUrl, { params: options }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),
      catchError(() => scheduled([], asapScheduler)),
    );
  }

  getEntityAuditEventIdentifier(entityAuditEvent: Pick<IEntityAuditEvent, 'id'>): number {
    return entityAuditEvent.id;
  }

  compareEntityAuditEvent(o1: Pick<IEntityAuditEvent, 'id'> | null, o2: Pick<IEntityAuditEvent, 'id'> | null): boolean {
    return o1 && o2 ? this.getEntityAuditEventIdentifier(o1) === this.getEntityAuditEventIdentifier(o2) : o1 === o2;
  }

  addEntityAuditEventToCollectionIfMissing<Type extends Pick<IEntityAuditEvent, 'id'>>(
    entityAuditEventCollection: Type[],
    ...entityAuditEventsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const entityAuditEvents: Type[] = entityAuditEventsToCheck.filter(isPresent);
    if (entityAuditEvents.length > 0) {
      const entityAuditEventCollectionIdentifiers = entityAuditEventCollection.map(entityAuditEventItem =>
        this.getEntityAuditEventIdentifier(entityAuditEventItem),
      );
      const entityAuditEventsToAdd = entityAuditEvents.filter(entityAuditEventItem => {
        const entityAuditEventIdentifier = this.getEntityAuditEventIdentifier(entityAuditEventItem);
        if (entityAuditEventCollectionIdentifiers.includes(entityAuditEventIdentifier)) {
          return false;
        }
        entityAuditEventCollectionIdentifiers.push(entityAuditEventIdentifier);
        return true;
      });
      return [...entityAuditEventsToAdd, ...entityAuditEventCollection];
    }
    return entityAuditEventCollection;
  }

  protected convertValueFromClient<T extends IEntityAuditEvent | NewEntityAuditEvent | PartialUpdateEntityAuditEvent>(
    entityAuditEvent: T,
  ): RestOf<T> {
    return {
      ...entityAuditEvent,
      modifiedDate: entityAuditEvent.modifiedDate?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestEntityAuditEvent): IEntityAuditEvent {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestEntityAuditEvent[]): IEntityAuditEvent[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
