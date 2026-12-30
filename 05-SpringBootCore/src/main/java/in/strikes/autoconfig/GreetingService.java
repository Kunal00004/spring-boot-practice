package in.strikes.autoconfig;

// Plain class (no @Component) used to demonstrate how Spring Boot creates a default bean
// via Auto-Configuration AND backs off if the developer defines their own custom @Bean.
public class GreetingService {

    private final String source;

    public GreetingService(String source) {
        this.source = source;
    }

    public void greet() {
        System.out.println("Hello from -> " + source);
    }
}
