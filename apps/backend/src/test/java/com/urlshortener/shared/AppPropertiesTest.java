package com.urlshortener.shared;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppPropertiesTest {
    @Test
    void defaultsAndTrailingSlashNormalization() {
        var props = new AppProperties("http://x.test/", false, null, null, null);
        assertThat(props.baseUrl()).isEqualTo("http://x.test");
        assertThat(props.rateLimit().createPerMinute()).isEqualTo(60);
        assertThat(props.rateLimit().miss404PerMinute()).isEqualTo(30);
    }
}
