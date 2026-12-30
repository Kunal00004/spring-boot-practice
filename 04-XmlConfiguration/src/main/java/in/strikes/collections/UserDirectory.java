package in.strikes.collections;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class UserDirectory {

    private final List<String> userNames;
    private final Set<String> roles;
    private final Map<String, String> userEmails;

    public UserDirectory(List<String> userNames, Set<String> roles, Map<String, String> userEmails) {
        this.userNames = userNames;
        this.roles = roles;
        this.userEmails = userEmails;
    }

    public List<String> getUserNames() {
        return userNames;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public Map<String, String> getUserEmails() {
        return userEmails;
    }
}
