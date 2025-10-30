package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.User;

import java.util.Comparator;
import java.util.List;

public class UserRepository extends GenericReppository<User> {
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);

    public UserRepository() {
        super(User::username, "User");
    }

    public List<User> sortByUsername() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::username));
        logger.info("Sorted {} by username in ascending order", "User");
        return allUsers;
    }

    public List<User> sortByEmail() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::email));
        logger.info("Sorted {} by email in ascending order", "User");
        return allUsers;
    }

    public List<User> sortByRegistrationDate() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::registrationDate));
        logger.info("Sorted {} by registration date (oldest first)", "User");
        return allUsers;
    }

    public List<User> sortByRegistrationDateDesc() {
        List<User> allUsers = getAll();
        allUsers.sort(
                Comparator.comparing(User::registrationDate)
                        .reversed()
                        .thenComparing(User::username)
        );
        logger.info("Sorted {} by registration date (newest first) and username", "User");
        return allUsers;
    }
}
