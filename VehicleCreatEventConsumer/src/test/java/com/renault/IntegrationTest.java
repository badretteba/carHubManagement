package com.renault;

import com.renault.config.AsyncSyncConfiguration;
import com.renault.config.EmbeddedKafka;
import com.renault.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = { VehicleCreatEventConsumerApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class })
@EmbeddedKafka
public @interface IntegrationTest {
}
