package com.bank.service;

import com.bank.dto.CustomerRequest;
import com.bank.dto.CustomerResponse;
import com.bank.dto.CustomerSummaryResponse;
import com.bank.exception.DuplicateResourceException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Customer;
import com.bank.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Customer already exists with email: " + normalizedEmail);
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName().trim());
        customer.setLastName(request.getLastName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(request.getPhone().trim());
        customer.setAddress(request.getAddress().trim());

        Customer saved = customerRepository.save(customer);
        return CustomerResponse.from(saved);
    }

    public List<CustomerResponse> getCustomers(String query) {
        List<Customer> customers = (query == null || query.isBlank())
            ? customerRepository.findAll()
            : customerRepository.searchByNameOrId(query);

        return customers.stream()
            .map(CustomerResponse::from)
            .toList();
    }

    public List<CustomerSummaryResponse> getAllCustomerSummaries() {
        return customerRepository.findAllWithAccountSummary();
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return CustomerResponse.from(customer);
    }

    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailExcludingId(normalizedEmail, id)) {
            throw new DuplicateResourceException("Email is already in use by another customer: " + normalizedEmail);
        }

        Customer updated = new Customer();
        updated.setFirstName(request.getFirstName().trim());
        updated.setLastName(request.getLastName().trim());
        updated.setEmail(normalizedEmail);
        updated.setPhone(request.getPhone().trim());
        updated.setAddress(request.getAddress().trim());

        customerRepository.update(id, updated);
        Customer refreshed = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return CustomerResponse.from(refreshed);
    }
}
