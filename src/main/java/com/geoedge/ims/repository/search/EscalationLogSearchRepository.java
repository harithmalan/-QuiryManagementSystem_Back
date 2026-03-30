package com.geoedge.ims.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.geoedge.ims.domain.EscalationLog;
import com.geoedge.ims.repository.EscalationLogRepository;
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
 * Spring Data Elasticsearch repository for the {@link EscalationLog} entity.
 */
public interface EscalationLogSearchRepository
    extends ElasticsearchRepository<EscalationLog, Long>, EscalationLogSearchRepositoryInternal {}

interface EscalationLogSearchRepositoryInternal {
    Page<EscalationLog> search(String query, Pageable pageable);

    Page<EscalationLog> search(Query query);

    @Async
    void index(EscalationLog entity);

    @Async
    void deleteFromIndexById(Long id);
}

class EscalationLogSearchRepositoryInternalImpl implements EscalationLogSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final EscalationLogRepository repository;

    EscalationLogSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, EscalationLogRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<EscalationLog> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<EscalationLog> search(Query query) {
        SearchHits<EscalationLog> searchHits = elasticsearchTemplate.search(query, EscalationLog.class);
        List<EscalationLog> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(EscalationLog entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), EscalationLog.class);
    }
}
