import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable, asapScheduler, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { ITicketComment, NewTicketComment } from '../ticket-comment.model';

export type PartialUpdateTicketComment = Partial<ITicketComment> & Pick<ITicketComment, 'id'>;

@Injectable()
export class TicketCommentsService {
  readonly ticketCommentsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly ticketCommentsResource = httpResource<ITicketComment[]>(() => {
    const params = this.ticketCommentsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of ticketComment that have been fetched. It is updated when the ticketCommentsResource emits a new value.
   * In case of error while fetching the ticketComments, the signal is set to an empty array.
   */
  readonly ticketComments = computed(() => (this.ticketCommentsResource.hasValue() ? this.ticketCommentsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/ticket-comments');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/ticket-comments/_search');
}

@Injectable({ providedIn: 'root' })
export class TicketCommentService extends TicketCommentsService {
  protected readonly http = inject(HttpClient);

  create(ticketComment: NewTicketComment): Observable<ITicketComment> {
    return this.http.post<ITicketComment>(this.resourceUrl, ticketComment);
  }

  update(ticketComment: ITicketComment): Observable<ITicketComment> {
    return this.http.put<ITicketComment>(
      `${this.resourceUrl}/${encodeURIComponent(this.getTicketCommentIdentifier(ticketComment))}`,
      ticketComment,
    );
  }

  partialUpdate(ticketComment: PartialUpdateTicketComment): Observable<ITicketComment> {
    return this.http.patch<ITicketComment>(
      `${this.resourceUrl}/${encodeURIComponent(this.getTicketCommentIdentifier(ticketComment))}`,
      ticketComment,
    );
  }

  find(id: number): Observable<ITicketComment> {
    return this.http.get<ITicketComment>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ITicketComment[]>> {
    const options = createRequestOption(req);
    return this.http.get<ITicketComment[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<ITicketComment[]> {
    const options = createRequestOption(req);
    return this.http
      .get<ITicketComment[]>(this.resourceSearchUrl, { params: options })
      .pipe(catchError(() => scheduled([], asapScheduler)));
  }

  getTicketCommentIdentifier(ticketComment: Pick<ITicketComment, 'id'>): number {
    return ticketComment.id;
  }

  compareTicketComment(o1: Pick<ITicketComment, 'id'> | null, o2: Pick<ITicketComment, 'id'> | null): boolean {
    return o1 && o2 ? this.getTicketCommentIdentifier(o1) === this.getTicketCommentIdentifier(o2) : o1 === o2;
  }

  addTicketCommentToCollectionIfMissing<Type extends Pick<ITicketComment, 'id'>>(
    ticketCommentCollection: Type[],
    ...ticketCommentsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const ticketComments: Type[] = ticketCommentsToCheck.filter(isPresent);
    if (ticketComments.length > 0) {
      const ticketCommentCollectionIdentifiers = ticketCommentCollection.map(ticketCommentItem =>
        this.getTicketCommentIdentifier(ticketCommentItem),
      );
      const ticketCommentsToAdd = ticketComments.filter(ticketCommentItem => {
        const ticketCommentIdentifier = this.getTicketCommentIdentifier(ticketCommentItem);
        if (ticketCommentCollectionIdentifiers.includes(ticketCommentIdentifier)) {
          return false;
        }
        ticketCommentCollectionIdentifiers.push(ticketCommentIdentifier);
        return true;
      });
      return [...ticketCommentsToAdd, ...ticketCommentCollection];
    }
    return ticketCommentCollection;
  }
}
