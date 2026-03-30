package com.geoedge.ims;

import com.geoedge.ims.config.AsyncSyncConfiguration;
import com.geoedge.ims.config.DatabaseTestcontainer;
import com.geoedge.ims.config.ElasticsearchTestConfiguration;
import com.geoedge.ims.config.ElasticsearchTestContainer;
import com.geoedge.ims.config.JacksonConfiguration;
import com.geoedge.ims.config.TestSecurityConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        QuieryMsApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        TestSecurityConfiguration.class,
        com.geoedge.ims.config.JacksonHibernateConfiguration.class,
        ElasticsearchTestConfiguration.class,
    }
)
@ImportTestcontainers({ DatabaseTestcontainer.class, ElasticsearchTestContainer.class })
public @interface IntegrationTest {}
