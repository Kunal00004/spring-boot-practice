package in.strikes.di;

import in.strikes.di.payment.PaymentService;

// Demonstrates Setter Injection in XML (<property name="paymentService" ref="..."/>)
// NOTE: Field Injection is NOT possible in XML because XML cannot directly target private fields.
public class SetterOrderService {

    private PaymentService paymentService;

    // Spring creates the empty object first using the default constructor, then calls this setter.
    // NAMING RULE: XML property name="paymentService" automatically invokes setPaymentService().
    // If renamed to setPaymentServiceBean(), XML must use name="paymentServiceBean".
    public void setPaymentService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void placeOrder() {
        paymentService.pay();
        System.out.println("Order Placed (Setter DI)!");
    }
}
