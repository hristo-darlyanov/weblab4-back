package hristo.bg.config;

import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class CorsFilter implements Filter {

    private final AppConfig cfg;

    @Inject
    public CorsFilter(AppConfig cfg) {
        this.cfg = cfg;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse r = (HttpServletResponse) res;
        if ("OPTIONS".equalsIgnoreCase(((jakarta.servlet.http.HttpServletRequest) req).getMethod())) {
            r.setStatus(200);
            return;
        }

        r.setHeader("Access-Control-Allow-Origin", cfg.corsAllowedOrigin);
        r.setHeader("Access-Control-Allow-Credentials", "true");
        r.setHeader("Access-Control-Allow-Headers", "Content-Type");
        r.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        r.setHeader("Vary", "Origin");
        r.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        r.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS");


        chain.doFilter(req, res);
    }
}
