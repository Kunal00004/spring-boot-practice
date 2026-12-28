package in.strikes.basic;

import org.springframework.stereotype.Component;

@Component
public class OrderService {

    // With Constructor Injection: Step 4 (Instantiation) + Step 5 (DI) happen TOGETHER.
    // With Field/Setter Injection (@Autowired on field): Step 4 happens first (empty object), then Step 5 (DI).
    private final PaymentService paymentService;

    // Single constructor -> @Autowired is optional
    public OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
        System.out.println("2. OrderService Created (with PaymentService injected)");
    }

    public void placeOrder() {
        System.out.println("Order Placed!");
        paymentService.pay();
    }
}
