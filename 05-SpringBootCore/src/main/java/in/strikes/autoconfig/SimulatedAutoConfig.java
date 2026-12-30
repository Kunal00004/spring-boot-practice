package in.strikes.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * Simulates how Spring Boot's internal @AutoConfiguration classes work behind the scenes:
 *   1. @ConditionalOnClass      -> Activate ONLY if the required class exists on the classpath (pom.xml)
 *   2. @ConditionalOnMissingBean -> Create this default bean ONLY if the developer did NOT create their own
 */
@AutoConfiguration
@ConditionalOnClass(GreetingService.class)
public class SimulatedAutoConfig {

    @Bean
    @ConditionalOnMissingBean(GreetingService.class)
    public GreetingService defaultGreetingService() {
        return new GreetingService("Spring Boot Style Auto-Configured Default Bean");
    }
}
