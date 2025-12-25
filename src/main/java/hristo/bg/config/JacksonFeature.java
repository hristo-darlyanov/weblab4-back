package hristo.bg.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.glassfish.jersey.jackson.internal.jackson.jaxrs.json.JacksonJaxbJsonProvider;

public final class JacksonFeature {
    public static JacksonJaxbJsonProvider provider() {
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        return new JacksonJaxbJsonProvider(om, JacksonJaxbJsonProvider.DEFAULT_ANNOTATIONS);
    }
}
