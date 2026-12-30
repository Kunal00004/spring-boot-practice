package in.strikes.collections;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class CollectionXmlMain {
    public static void main(String[] args) {
        ApplicationContext context = new ClassPathXmlApplicationContext("collection-beans.xml");

        UserDirectory directory = context.getBean("userDirectory", UserDirectory.class);
        System.out.println("Users (List): " + directory.getUserNames());
        System.out.println("Roles (Set) : " + directory.getRoles());
        System.out.println("Emails (Map): " + directory.getUserEmails());
    }
}
