package hristo.bg;

import hristo.bg.config.AppConfig;
import hristo.bg.config.CorsFilter;
import hristo.bg.config.JerseyConfig;
import hristo.bg.db.Db;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.FilterHolder;
import org.glassfish.jersey.servlet.ServletContainer;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import jakarta.servlet.DispatcherType;
import java.util.EnumSet;

public final class Main {
    public static void main(String[] args) throws Exception {
        AppConfig cfg = AppConfig.load();
        Db.init(cfg);

        Server server = new Server(cfg.port);

        ServletContextHandler context = new ServletContextHandler();
        context.setContextPath("/");

        ServletHolder jersey = new ServletHolder(new ServletContainer(new JerseyConfig(cfg)));
        jersey.setInitOrder(1);
        context.addServlet(jersey, "/*");

        FilterHolder cors = new FilterHolder(new CorsFilter(cfg));
        context.addFilter(cors, "/*", EnumSet.of(DispatcherType.REQUEST));

        server.setHandler(context);

        server.start();
        System.out.println("Backend started on http://localhost:" + cfg.port);
        server.join();
    }
}

// Must implement JWT tokens instead of storing password in session

// Extra:
// /premium. Basically a user can become a premium or super-premium user and be allowed to have 5, 10, etc. new results stored in the DB per day.
// Roles should be added using Rbac. JWT something something something rbac