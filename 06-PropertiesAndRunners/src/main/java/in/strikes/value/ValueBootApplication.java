package in.strikes.value;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ValueBootApplication {

    public static void main(String[] args) {
        // Temporary getBean() approach just to inspect @Value output.
        // See 'in.strikes.runners' for the clean Spring Boot way (without touching ApplicationContext)!
        ConfigurableApplicationContext context = SpringApplication.run(ValueBootApplication.class, args);

        PaymentGateway gateway = context.getBean(PaymentGateway.class);
        gateway.printDetails();
    }
}
