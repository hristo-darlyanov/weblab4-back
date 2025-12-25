package hristo.bg.config;

import hristo.bg.auth.JwtAuthFilter;
import hristo.bg.resource.AuthResource;
import hristo.bg.resource.PremiumResource;
import hristo.bg.resource.ResultsResource;
import org.glassfish.jersey.server.ResourceConfig;

public final class JerseyConfig extends ResourceConfig {
    public JerseyConfig(AppConfig cfg) {
        register(JacksonFeature.provider());

        register(AuthResource.class);
        register(ResultsResource.class);
        register(JwtAuthFilter.class);
        register(PremiumResource.class);
    }
}
