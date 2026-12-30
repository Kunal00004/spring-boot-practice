package in.strikes.di.payment;

public class UpiPaymentService implements PaymentService {

    private final String paymentMode;
    private final int retryCount;

    // Values are injected from di-beans.xml using <constructor-arg value="..."/>
    // Note: IntelliJ may warn "Could not autowire String/int" -> safe to ignore, XML handles it at runtime.
    public UpiPaymentService(String paymentMode, int retryCount) {
        this.paymentMode = paymentMode;
        this.retryCount = retryCount;
    }

    @Override
    public void pay() {
        System.out.println("Paying via " + paymentMode + " (max retries: " + retryCount + ")");
    }
}
