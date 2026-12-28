package in.strikes.lazy;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
//@Lazy   //by default is eager and  make bean in initial state, but if we use @Lazy then it will create bean when we call it
public class OrderService {
    PaymentService paymentService;

    //use @lazy to proxy object of payment service and it will create bean when we call it
    public OrderService(@Lazy PaymentService paymentService){
        this.paymentService=paymentService;
        System.out.println("OrderService Created");
    }

    public void orderPlace(){
        paymentService.payment();
        System.out.println("Order Placed");
    }
}
