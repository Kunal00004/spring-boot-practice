package in.strikes.scan.external;

import org.springframework.stereotype.Component;

// Lives in a SIBLING package (outside in.strikes.scan.app)!
// TRAP: With plain @SpringBootApplication, Spring Boot will IGNORE this class and throw
// NoSuchBeanDefinitionException unless scanBasePackages is overridden.
@Component
public class ExternalService {

    public void run() {
        System.out.println("ExternalService found (via scanBasePackages override)!");
    }
}
