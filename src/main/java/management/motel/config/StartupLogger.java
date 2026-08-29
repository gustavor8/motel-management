package management.motel.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StartupLogger implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        String javaVersion = System.getProperty("java.version", "26");
        String border = "==================================================================================";

        log.info("\n{}\n" +
                        "  🏨 MOTEL MANAGEMENT SYSTEM - APPLICATION INITIALIZED SUCCESSFULLY!\n" +
                        "{}\n" +
                        "  - Application Name : Motel Management System\n" +
                        "  - Java Runtime     : Java {}\n" +
                        "  - Server Port      : {}\n" +
                        "  - Database URL     : {}\n" +
                        "  - Swagger UI       : http://localhost:{}/swagger-ui.html\n" +
                        "  - API Docs         : http://localhost:{}/v3/api-docs\n" +
                        "  - Default Admin    : Username: admin | Password: admin123\n" +
                        "{}\n",
                border, border, javaVersion, serverPort, datasourceUrl, serverPort, serverPort, border);
    }
}
