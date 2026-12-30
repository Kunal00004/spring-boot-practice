package in.strikes.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/*
 * @SpringBootApplication is a 3-in-1 composite annotation combining:
 *   1. @SpringBootConfiguration -> Marks this class as the primary @Configuration class
 *   2. @EnableAutoConfiguration -> Tells Spring Boot to auto-create beans based on classpath dependencies
 *   3. @ComponentScan           -> Automatically scans 'in.strikes.core' and all its sub-packages
 */
@SpringBootApplication
public class CoreBootApplication {

    // Legal because @SpringBootApplication includes @SpringBootConfiguration!
    // Useful for plain classes or read-only 3rd-party JAR classes (e.g., BasicJsonParser).
    @Bean
    public UserService getUserServiceBean() {
        return new UserService();
    }

    public static void main(String[] args) {
        // SpringApplication.run() passes CoreBootApplication.class metadata (Reflection),
        // boots the IoC Container automatically, and returns ConfigurableApplicationContext.
        // NOTE: Manually calling context.getBean() in main() is only for learning demos;
        // in real Spring Boot apps, endpoints or runners trigger your services cleanly.
        ConfigurableApplicationContext context = SpringApplication.run(CoreBootApplication.class, args);

        OrderService orderService = context.getBean(OrderService.class);
        orderService.placeOrder();

        UserService userService = context.getBean(UserService.class);
        userService.showUser();
    }
}
