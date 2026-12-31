package in.strikes.configprops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ConfigPropsBootApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ConfigPropsBootApplication.class, args);

        PaymentGateway gateway = context.getBean(PaymentGateway.class);
        gateway.printConfig();
    }
}
