package in.strikes.autoconfig;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AutoConfigBootApplication {

    // EXPERIMENT: Uncomment this @Bean method and re-run!
    // Because SimulatedAutoConfig uses @ConditionalOnMissingBean, Spring Boot will automatically
    // back off from creating the default bean and use YOUR custom bean instead (no duplicate crash!).
    @Bean
    public GreetingService customGreetingService() {
        return new GreetingService("Developer's Custom @Bean Override");
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AutoConfigBootApplication.class, args);

        GreetingService greetingService = context.getBean(GreetingService.class);
        greetingService.greet();

        // Check whether Tomcat is on the classpath (explains why Tomcat does not start without starter-web)
        boolean isTomcatOnClasspath = isClassPresent("org.apache.catalina.startup.Tomcat");
        System.out.println("Is Tomcat on classpath (spring-boot-starter-web added)? " + isTomcatOnClasspath);
        System.out.println("Total Beans loaded in IoC Container (Yours + Auto-Configured): "
                + context.getBeanDefinitionCount());
    }

    private static boolean isClassPresent(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
