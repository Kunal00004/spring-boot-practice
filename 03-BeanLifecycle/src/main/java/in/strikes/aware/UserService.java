package in.strikes.aware;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component("userBean") // Custom bean name (default would be "userService")
public class UserService implements BeanNameAware, ApplicationContextAware {

    public UserService() {
        System.out.println("1. UserService Constructor Called");
    }

    // Callback method called automatically by Spring AFTER DI -> mostly used for logging/debugging
    @Override
    public void setBeanName(String name) {
        System.out.println("2. BeanNameAware Callback -> Bean Name is: " + name);
    }

    // Callback method giving reference to the IoC Container that created this bean
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        System.out.println("3. ApplicationContextAware Callback -> Container is: "
                + applicationContext.getClass().getSimpleName());
    }
}
