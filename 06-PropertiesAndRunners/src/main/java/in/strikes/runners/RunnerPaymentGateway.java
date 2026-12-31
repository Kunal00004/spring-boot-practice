package in.strikes.runners;

import org.springframework.stereotype.Component;

@Component
public class RunnerPaymentGateway {

    private final RunnerPaymentProperties props;

    public RunnerPaymentGateway(RunnerPaymentProperties props) {
        this.props = props;
    }

    public void printSummary() {
        System.out.println("Gateway=" + props.getType()
                + ", Retries=" + props.getRetryCount()
                + ", Enabled=" + props.isEnabled()
                + ", Timeout=" + props.getTimeout() + "ms");
    }
}
