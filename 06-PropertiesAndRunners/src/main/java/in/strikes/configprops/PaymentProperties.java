package in.strikes.configprops;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/*
 * Dedicated Configuration Properties class (Clean Enterprise Pattern):
 *   - Solves the problem of scattering dozens of error-prone @Value annotations.
 *   - CANONICAL PREFIX RULE: prefix MUST be lowercase kebab-case ("payment-property").
 *     Writing camelCase ("paymentProperty") fails with: "Prefix must be in canonical form".
 *   - RELAXED BINDING: 'payment-property.retry-count' in application.properties
 *     automatically maps to camelCase Java field 'retryCount'!
 *   - BOOLEAN CONVENTION: Name the field 'enabled' (not 'isEnabled') so standard JavaBean
 *     getter/setter names (isEnabled / setEnabled) match 'payment-property.enabled' cleanly.
 */
@Component
@ConfigurationProperties(prefix = "payment-property")
public class PaymentProperties {

    private String type;
    private int retryCount;
    private boolean enabled;
    private int timeout;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }
}
