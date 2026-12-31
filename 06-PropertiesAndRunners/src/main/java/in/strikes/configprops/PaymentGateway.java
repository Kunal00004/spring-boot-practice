package in.strikes.configprops;

import org.springframework.stereotype.Component;

/*
 * Standard Enterprise Pattern:
 * Instead of directly reading properties everywhere, inject the dedicated PaymentProperties bean
 * via Constructor DI into the business class (PaymentGateway) and expose only needed methods/getters.
 */
@Component
public class PaymentGateway {

    private final PaymentProperties paymentProperties;

    // Single constructor -> @Autowired is optional
    public PaymentGateway(PaymentProperties paymentProperties) {
        this.paymentProperties = paymentProperties;
    }

    public String getType() {
        return paymentProperties.getType();
    }

    public int getRetryCount() {
        return paymentProperties.getRetryCount();
    }

    public boolean isEnabled() {
        return paymentProperties.isEnabled();
    }

    public int getTimeout() {
        return paymentProperties.getTimeout();
    }

    public void printConfig() {
        System.out.println("[@ConfigurationProperties Demo] Type   : " + getType());
        System.out.println("[@ConfigurationProperties Demo] Retries: " + getRetryCount());
        System.out.println("[@ConfigurationProperties Demo] Enabled: " + isEnabled());
        System.out.println("[@ConfigurationProperties Demo] Timeout: " + getTimeout() + " ms");
    }
}
