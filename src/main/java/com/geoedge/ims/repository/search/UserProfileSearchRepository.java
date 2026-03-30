package com.geoedge.ims.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.repository.UserProfileRepository;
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
 * Spring Data Elasticsearch repository for the {@link UserProfile} entity.
 */
public interface UserProfileSearchRepository extends ElasticsearchRepository<UserProfile, Long>, UserProfileSearchRepositoryInternal {}

interface UserProfileSearchRepositoryInternal {
    Page<UserProfile> search(String query, Pageable pageable);

    Page<UserProfile> search(Query query);

    @Async
    void index(UserProfile entity);

    @Async
    void deleteFromIndexById(Long id);
}

class UserProfileSearchRepositoryInternalImpl implements UserProfileSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final UserProfileRepository repository;

    UserProfileSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, UserProfileRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<UserProfile> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<UserProfile> search(Query query) {
        SearchHits<UserProfile> searchHits = elasticsearchTemplate.search(query, UserProfile.class);
        List<UserProfile> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(UserProfile entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), UserProfile.class);
    }
}
