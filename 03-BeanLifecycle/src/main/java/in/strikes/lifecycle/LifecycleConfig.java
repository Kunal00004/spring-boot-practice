package in.strikes.lifecycle;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan
public class LifecycleConfig {

    // APPROACH 2 (Custom initMethod & destroyMethod with @Bean):
    // Uncomment below AND comment out @Component, @PostConstruct, @PreDestroy on CartService to test.
//    @Bean(initMethod = "start", destroyMethod = "stop")
//    public CartService getCartBean() {
//        return new CartService();
//    }
}
