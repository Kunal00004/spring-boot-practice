package in.strikes.core;

// Notice: NO @Component here!
// Registered via @Bean directly inside CoreBootApplication to prove that @SpringBootApplication
// includes @SpringBootConfiguration (so no separate AppConfig.java is required).
public class UserService {

    public void showUser() {
        System.out.println("UserService bean created via @Bean inside main @SpringBootApplication class!");
    }
}
