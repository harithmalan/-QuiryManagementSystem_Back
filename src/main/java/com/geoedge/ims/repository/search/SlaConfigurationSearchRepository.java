package com.geoedge.ims.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.geoedge.ims.domain.SlaConfiguration;
import com.geoedge.ims.repository.SlaConfigurationRepository;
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
 * Spring Data Elasticsearch repository for the {@link SlaConfiguration} entity.
 */
public interface SlaConfigurationSearchRepository
    extends ElasticsearchRepository<SlaConfiguration, Long>, SlaConfigurationSearchRepositoryInternal {}

interface SlaConfigurationSearchRepositoryInternal {
    Page<SlaConfiguration> search(String query, Pageable pageable);

    Page<SlaConfiguration> search(Query query);

    @Async
    void index(SlaConfiguration entity);

    @Async
    void deleteFromIndexById(Long id);
}

class SlaConfigurationSearchRepositoryInternalImpl implements SlaConfigurationSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final SlaConfigurationRepository repository;

    SlaConfigurationSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, SlaConfigurationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<SlaConfiguration> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<SlaConfiguration> search(Query query) {
        SearchHits<SlaConfiguration> searchHits = elasticsearchTemplate.search(query, SlaConfiguration.class);
        List<SlaConfiguration> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(SlaConfiguration entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), SlaConfiguration.class);
    }
}
