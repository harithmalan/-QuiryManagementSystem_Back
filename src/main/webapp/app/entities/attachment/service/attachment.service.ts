import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable, asapScheduler, scheduled } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { SearchWithPagination } from 'app/core/request/request.model';
import { isPresent } from 'app/core/util/operators';
import { IAttachment, NewAttachment } from '../attachment.model';

export type PartialUpdateAttachment = Partial<IAttachment> & Pick<IAttachment, 'id'>;

@Injectable()
export class AttachmentsService {
  readonly attachmentsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly attachmentsResource = httpResource<IAttachment[]>(() => {
    const params = this.attachmentsParams();
    if (!params) {
      return undefined;
    }
    return { url: params.query ? this.resourceSearchUrl : this.resourceUrl, params };
  });
  /**
   * This signal holds the list of attachment that have been fetched. It is updated when the attachmentsResource emits a new value.
   * In case of error while fetching the attachments, the signal is set to an empty array.
   */
  readonly attachments = computed(() => (this.attachmentsResource.hasValue() ? this.attachmentsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/attachments');
  protected readonly resourceSearchUrl = this.applicationConfigService.getEndpointFor('api/attachments/_search');
}

@Injectable({ providedIn: 'root' })
export class AttachmentService extends AttachmentsService {
  protected readonly http = inject(HttpClient);

  create(attachment: NewAttachment): Observable<IAttachment> {
    return this.http.post<IAttachment>(this.resourceUrl, attachment);
  }

  update(attachment: IAttachment): Observable<IAttachment> {
    return this.http.put<IAttachment>(`${this.resourceUrl}/${encodeURIComponent(this.getAttachmentIdentifier(attachment))}`, attachment);
  }

  partialUpdate(attachment: PartialUpdateAttachment): Observable<IAttachment> {
    return this.http.patch<IAttachment>(`${this.resourceUrl}/${encodeURIComponent(this.getAttachmentIdentifier(attachment))}`, attachment);
  }

  find(id: number): Observable<IAttachment> {
    return this.http.get<IAttachment>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAttachment[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAttachment[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  search(req: SearchWithPagination): Observable<IAttachment[]> {
    const options = createRequestOption(req);
    return this.http.get<IAttachment[]>(this.resourceSearchUrl, { params: options }).pipe(catchError(() => scheduled([], asapScheduler)));
  }

  getAttachmentIdentifier(attachment: Pick<IAttachment, 'id'>): number {
    return attachment.id;
  }

  compareAttachment(o1: Pick<IAttachment, 'id'> | null, o2: Pick<IAttachment, 'id'> | null): boolean {
    return o1 && o2 ? this.getAttachmentIdentifier(o1) === this.getAttachmentIdentifier(o2) : o1 === o2;
  }

  addAttachmentToCollectionIfMissing<Type extends Pick<IAttachment, 'id'>>(
    attachmentCollection: Type[],
    ...attachmentsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const attachments: Type[] = attachmentsToCheck.filter(isPresent);
    if (attachments.length > 0) {
      const attachmentCollectionIdentifiers = attachmentCollection.map(attachmentItem => this.getAttachmentIdentifier(attachmentItem));
      const attachmentsToAdd = attachments.filter(attachmentItem => {
        const attachmentIdentifier = this.getAttachmentIdentifier(attachmentItem);
        if (attachmentCollectionIdentifiers.includes(attachmentIdentifier)) {
          return false;
        }
        attachmentCollectionIdentifiers.push(attachmentIdentifier);
        return true;
      });
      return [...attachmentsToAdd, ...attachmentCollection];
    }
    return attachmentCollection;
  }
}
