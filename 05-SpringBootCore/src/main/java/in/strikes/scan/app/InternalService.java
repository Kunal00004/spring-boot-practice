package in.strikes.scan.app;

import org.springframework.stereotype.Component;

// Lives inside the SAME package as ScanBootApplication -> scanned automatically by default convention.
@Component
public class InternalService {

    public void run() {
        System.out.println("InternalService found (inside main application package)!");
    }
}
