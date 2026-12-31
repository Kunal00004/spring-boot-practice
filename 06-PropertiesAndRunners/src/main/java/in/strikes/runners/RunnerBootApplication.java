package in.strikes.runners;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * CLEAN SPRING BOOT ENTRY POINT (Best Practice):
 *   - Notice: NO ApplicationContext variable, NO manual context.getBean(...) calls!
 *   - SpringApplication.run() boots the IoC Container, binds application.properties, wires all beans,
 *     and then automatically invokes MyApplicationRunner & MyCommandLineRunner!
 *
 * TERMINAL RUN COMMAND (from 06-PropertiesAndRunners folder):
 *   mvn spring-boot:run -Dspring-boot.run.main-class=in.strikes.runners.RunnerBootApplication -Dspring-boot.run.arguments="--mode=prod hello"
 */
@SpringBootApplication
public class RunnerBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(RunnerBootApplication.class, args);
    }
}
