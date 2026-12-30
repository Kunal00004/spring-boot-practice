package in.strikes.di;

import in.strikes.di.payment.PaymentService;

// Demonstrates Constructor Injection in XML (<constructor-arg ref="..."/>)
public class OrderService {

    private final PaymentService paymentService;

    public OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void placeOrder() {
        paymentService.pay();
        System.out.println("Order Placed (Constructor DI)!");
    }
}
