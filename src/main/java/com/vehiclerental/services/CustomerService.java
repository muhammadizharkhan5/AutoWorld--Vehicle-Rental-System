package com.vehiclerental.services;

import com.vehiclerental.dao.CustomerDAO;
import com.vehiclerental.dao.RentalDAO;
import com.vehiclerental.dao.SaleDAO;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Sale;

import java.util.List;
import java.util.Optional;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RentalDAO rentalDAO = new RentalDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    public List<Customer> searchCustomers(String keyword) {
        return customerDAO.searchCustomers(keyword);
    }

    public Optional<Customer> getCustomerById(int id) {
        return customerDAO.findById(id);
    }

    public Customer addCustomer(Customer customer) {
        if (customer == null) {
            throw new ValidationException("Customer details cannot be null.");
        }
        return customerDAO.save(customer);
    }

    public boolean updateCustomer(Customer customer) {
        if (customer == null || customer.getCustomerId() <= 0) {
            throw new ValidationException("Valid customer ID is required.");
        }
        return customerDAO.update(customer);
    }

    public boolean deleteCustomer(int customerId) {
        return customerDAO.delete(customerId);
    }

    public List<Rental> getCustomerRentalHistory(int customerId) {
        return rentalDAO.findByCustomerId(customerId);
    }

    public List<Sale> getCustomerPurchaseHistory(int customerId) {
        return saleDAO.findByCustomerId(customerId);
    }
}