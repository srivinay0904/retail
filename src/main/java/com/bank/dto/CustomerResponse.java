package com.bank.dto;

import com.bank.model.Customer;
import java.time.LocalDateTime;

public class CustomerResponse {
    private Long customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;

    public static CustomerResponse from(Customer c) {
        CustomerResponse res = new CustomerResponse();
        res.customerId = c.getCustomerId();
        res.firstName = c.getFirstName();
        res.lastName = c.getLastName();
        res.email = c.getEmail();
        res.phone = c.getPhone();
        res.address = c.getAddress();
        res.createdAt = c.getCreatedAt();
        return res;
    }

    public Long getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
