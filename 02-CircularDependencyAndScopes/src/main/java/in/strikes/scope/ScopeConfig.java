package in.strikes.scope;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan
public class ScopeConfig {
    @Bean("o1")
    public OrderService orderService1(){
        return new OrderService();
    }
    @Bean("02")
    public OrderService orderService2(){
        return new OrderService();
    }
}