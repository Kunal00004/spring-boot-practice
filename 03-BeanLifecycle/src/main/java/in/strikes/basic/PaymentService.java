package in.strikes.basic;

import org.springframework.stereotype.Component;

@Component
public class PaymentService {

    public PaymentService() {
        // Spring is dependency-aware: even if it tries to create OrderService first,
        // it pauses and creates PaymentService first because OrderService needs it.
        System.out.println("1. PaymentService Created");
    }

    public void pay() {
        System.out.println("Payment Done!");
    }
}
