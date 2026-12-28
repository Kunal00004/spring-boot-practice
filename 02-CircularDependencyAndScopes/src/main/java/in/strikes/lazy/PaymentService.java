package in.strikes.lazy;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@Lazy   //by default is eager and  make bean in initial state, but if we use @Lazy then it will create bean when we call it
public class PaymentService {

    public PaymentService(){
        System.out.println("Payment Service created");
    }
    public void payment(){
        System.out.println("Payment done");
    }
}
