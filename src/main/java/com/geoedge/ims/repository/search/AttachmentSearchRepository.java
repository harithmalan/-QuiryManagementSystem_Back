package com.geoedge.ims.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.geoedge.ims.domain.Attachment;
import com.geoedge.ims.repository.AttachmentRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link Attachment} entity.
 */
public interface AttachmentSearchRepository extends ElasticsearchRepository<Attachment, Long>, AttachmentSearchRepositoryInternal {}

interface AttachmentSearchRepositoryInternal {
    Page<Attachment> search(String query, Pageable pageable);

    Page<Attachment> search(Query query);

    @Async
    void index(Attachment entity);

    @Async
    void deleteFromIndexById(Long id);
}

class AttachmentSearchRepositoryInternalImpl implements AttachmentSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final AttachmentRepository repository;

    AttachmentSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, AttachmentRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Attachment> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Attachment> search(Query query) {
        SearchHits<Attachment> searchHits = elasticsearchTemplate.search(query, Attachment.class);
        List<Attachment> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Attachment entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Attachment.class);
    }
}
