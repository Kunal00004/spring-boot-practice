package in.strikes.core;

import org.springframework.stereotype.Component;

// Same Spring Core annotation! Spring Boot scans this automatically because it lives
// inside the same package as CoreBootApplication.
@Component
public class PaymentService {

    public void pay() {
        System.out.println("Payment Done!");
    }
}
