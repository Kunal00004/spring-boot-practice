package in.strikes.lifecycle;

// Zero Spring or Jakarta annotations! Lifecycle methods can have ANY custom names.
public class UserService {

    public UserService() {
        System.out.println("1. [Constructor] UserService Created");
    }

    // Registered via init-method="init" in XML (XML equivalent of @PostConstruct)
    public void init() {
        System.out.println("2. [init-method] UserService Initialized -> Bean Ready");
    }

    public void useService() {
        System.out.println("3. [Usage] UserService is running business logic");
    }

    // Registered via destroy-method="cleanup" in XML (XML equivalent of @PreDestroy)
    // TRAP: Runs on context.close() for singleton beans ONLY — skipped for prototype beans!
    public void cleanup() {
        System.out.println("4. [destroy-method] UserService Cleanup -> Bean Destroyed");
    }
}
