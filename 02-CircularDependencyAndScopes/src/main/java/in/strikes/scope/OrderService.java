package in.strikes.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

//@Component
//@Scope("singleton")   //by default eager
//@Scope("prototype")   //lazy initialization
public class OrderService {
    OrderService(){
        System.out.println("OrderService Created");
    }
    void orderPlace(){
        System.out.println("Order Place");
    }

}
