package in.strikes.scan.app;

import in.strikes.scan.external.ExternalService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

// Spring Boot is an OPINIONATED framework: by default it only scans 'in.strikes.scan.app'.
// Overriding with scanBasePackages lets us include sibling/outside packages too.
// (Try removing scanBasePackages to watch ExternalService fail with NoSuchBeanDefinitionException!)
@SpringBootApplication(scanBasePackages = {"in.strikes.scan.app", "in.strikes.scan.external"})
public class ScanBootApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ScanBootApplication.class, args);

        InternalService internal = context.getBean(InternalService.class);
        internal.run();

        ExternalService external = context.getBean(ExternalService.class);
        external.run();
    }
}
