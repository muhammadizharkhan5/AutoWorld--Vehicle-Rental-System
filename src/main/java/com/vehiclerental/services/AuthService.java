package com.vehiclerental.services;

import com.vehiclerental.dao.CustomerDAO;
import com.vehiclerental.dao.UserDAO;
import com.vehiclerental.exceptions.AuthenticationException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.User;
import com.vehiclerental.utils.PasswordUtils;
import com.vehiclerental.utils.ValidationUtils;

import java.util.List;

public class AuthService {

    private static User currentUser;
    private static Customer currentCustomer;

    private final UserDAO userDAO = new UserDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public User login(String username, String plainPassword) {
        String cleanUser = ValidationUtils.requireNonBlank(username, "Username");
        String cleanPass = ValidationUtils.requireNonBlank(plainPassword, "Password");

        User user = userDAO.findByUsername(cleanUser)
            .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!user.isActive()) {
            throw new AuthenticationException("This user account has been deactivated. Contact an administrator.");
        }

        if (!PasswordUtils.verifyPassword(cleanPass, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        currentCustomer = null;
        currentUser = user;
        return user;
    }

    public Customer loginCustomerByPhoneOrEmail(String identifier) {
        String query = ValidationUtils.requireNonBlank(identifier, "Phone Number or Email").trim();
        List<Customer> matches = customerDAO.searchCustomers(query);

        for (Customer c : matches) {
            if (c.getPhoneNumber().equalsIgnoreCase(query) || c.getEmail().equalsIgnoreCase(query)) {
                currentUser = null;
                currentCustomer = c;
                return c;
            }
        }
        throw new AuthenticationException("No registered customer found with this phone or email. Please register as a new customer first.");
    }

    public static void setCurrentCustomer(Customer customer) {
        currentUser = null;
        currentCustomer = customer;
    }

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static boolean isCustomerLoggedIn() {
        return currentCustomer != null;
    }

    public void logout() {
        currentUser = null;
        currentCustomer = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new AuthenticationException("Administrator privileges are required for this operation.");
        }
    }
}