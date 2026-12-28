package in.strikes.basic;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration // Meta-annotated with @Component, so IoC Container manages BasicConfig as a bean too
@ComponentScan // Scans only in.strikes.basic package by default
public class BasicConfig {

    // Normal method (not @Bean) just to prove we can fetch BasicConfig itself from the container
    public void demo() {
        System.out.println("BasicConfig is also managed as a Spring Bean!");
    }
}
