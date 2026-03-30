import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, asapScheduler, map, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { IEscalationLog, NewEscalationLog } from '../escalation-log.model';

export type PartialUpdateEscalationLog = Partial<IEscalationLog> & Pick<IEscalationLog, 'id'>;

type RestOf<T extends IEscalationLog | NewEscalationLog> = Omit<T, 'escalatedAt'> & {
  escalatedAt?: string | null;
};

export type RestEscalationLog = RestOf<IEscalationLog>;

export type NewRestEscalationLog = RestOf<NewEscalationLog>;

export type PartialUpdateRestEscalationLog = RestOf<PartialUpdateEscalationLog>;

@Injectable()
export class EscalationLogsService {
  readonly escalationLogsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly escalationLogsResource = httpResource<RestEscalationLog[]>(() => {
    const params = this.escalationLogsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of escalationLog that have been fetched. It is updated when the escalationLogsResource emits a new value.
   * In case of error while fetching the escalationLogs, the signal is set to an empty array.
   */
  readonly escalationLogs = computed(() =>
    (this.escalationLogsResource.hasValue() ? this.escalationLogsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/escalation-logs');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/escalation-logs/_search');

  protected convertValueFromServer(restEscalationLog: RestEscalationLog): IEscalationLog {
    return {
      ...restEscalationLog,
      escalatedAt: restEscalationLog.escalatedAt ? dayjs(restEscalationLog.escalatedAt) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class EscalationLogService extends EscalationLogsService {
  protected readonly http = inject(HttpClient);

  create(escalationLog: NewEscalationLog): Observable<IEscalationLog> {
    const copy = this.convertValueFromClient(escalationLog);
    return this.http.post<RestEscalationLog>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(escalationLog: IEscalationLog): Observable<IEscalationLog> {
    const copy = this.convertValueFromClient(escalationLog);
    return this.http
      .put<RestEscalationLog>(`${this.resourceUrl}/${encodeURIComponent(this.getEscalationLogIdentifier(escalationLog))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(escalationLog: PartialUpdateEscalationLog): Observable<IEscalationLog> {
    const copy = this.convertValueFromClient(escalationLog);
    return this.http
      .patch<RestEscalationLog>(`${this.resourceUrl}/${encodeURIComponent(this.getEscalationLogIdentifier(escalationLog))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IEscalationLog> {
    return this.http
      .get<RestEscalationLog>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IEscalationLog[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestEscalationLog[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<IEscalationLog[]> {
    const options = createRequestOption(req);
    return this.http.get<RestEscalationLog[]>(this.resourceSearchUrl, { params: options }).pipe(
      map(res => this.convertResponseArrayFromServer(res)),
      catchError(() => scheduled([], asapScheduler)),
    );
  }

  getEscalationLogIdentifier(escalationLog: Pick<IEscalationLog, 'id'>): number {
    return escalationLog.id;
  }

  compareEscalationLog(o1: Pick<IEscalationLog, 'id'> | null, o2: Pick<IEscalationLog, 'id'> | null): boolean {
    return o1 && o2 ? this.getEscalationLogIdentifier(o1) === this.getEscalationLogIdentifier(o2) : o1 === o2;
  }

  addEscalationLogToCollectionIfMissing<Type extends Pick<IEscalationLog, 'id'>>(
    escalationLogCollection: Type[],
    ...escalationLogsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const escalationLogs: Type[] = escalationLogsToCheck.filter(isPresent);
    if (escalationLogs.length > 0) {
      const escalationLogCollectionIdentifiers = escalationLogCollection.map(escalationLogItem =>
        this.getEscalationLogIdentifier(escalationLogItem),
      );
      const escalationLogsToAdd = escalationLogs.filter(escalationLogItem => {
        const escalationLogIdentifier = this.getEscalationLogIdentifier(escalationLogItem);
        if (escalationLogCollectionIdentifiers.includes(escalationLogIdentifier)) {
          return false;
        }
        escalationLogCollectionIdentifiers.push(escalationLogIdentifier);
        return true;
      });
      return [...escalationLogsToAdd, ...escalationLogCollection];
    }
    return escalationLogCollection;
  }

  protected convertValueFromClient<T extends IEscalationLog | NewEscalationLog | PartialUpdateEscalationLog>(escalationLog: T): RestOf<T> {
    return {
      ...escalationLog,
      escalatedAt: escalationLog.escalatedAt?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestEscalationLog): IEscalationLog {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestEscalationLog[]): IEscalationLog[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
