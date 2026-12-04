package com.example.firstjavacrudrest.controller;

import com.example.firstjavacrudrest.model.Customer;
import com.example.firstjavacrudrest.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearCustomers() {
        customerRepository.deleteAll();
    }

    @Test
    void getsAllCustomers() throws Exception {
        customerRepository.save(new Customer("John", "Smith", "john@example.com"));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("John"));
    }

    @Test
    void getsCustomerById() throws Exception {
        Customer customer = customerRepository.save(
                new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(get("/api/customers/{id}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    void createsCustomer() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Alex", "Green", "alex@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("alex@example.com"));
    }

    @Test
    void rejectsInvalidCustomer() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("", "Green", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("firstName")));
    }

    @Test
    void updatesCustomer() throws Exception {
        Customer customer = customerRepository.save(
                new Customer("Alex", "Green", "alex@example.com"));

        mockMvc.perform(put("/api/customers/{id}", customer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Alex", "Blue", "alex.blue@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Blue"))
                .andExpect(jsonPath("$.email").value("alex.blue@example.com"));
    }

    @Test
    void deletesCustomer() throws Exception {
        Customer customer = customerRepository.save(
                new Customer("Sam", "Brown", "sam@example.com"));

        mockMvc.perform(delete("/api/customers/{id}", customer.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void filtersByFirstOrLastNameWithoutCaseSensitivity() throws Exception {
        customerRepository.save(new Customer("John", "Smith", "john@example.com"));
        customerRepository.save(new Customer("Janet", "JOHNSON", "janet@example.com"));
        customerRepository.save(new Customer("Alex", "Green", "alex@example.com"));

        mockMvc.perform(get("/api/customers").param("name", "jOhN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void returnsNotFoundForMissingCustomer() throws Exception {
        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("999")));
    }

    @Test
    void returnsApplicationInformation() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("73495"))
                .andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    @Test
    void returnsStatisticsWithDynamicCustomerCountAndContributorId() throws Exception {
        customerRepository.save(new Customer("Taylor", "Jones", "taylor@example.com"));
        customerRepository.save(new Customer("Morgan", "Lee", "morgan@example.com"));

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.totalCustomers").value(2))
                .andExpect(jsonPath("$.contributorStudentId").value("73588"));
    }

    private String customerJson(String firstName, String lastName, String email) throws Exception {
        return objectMapper.writeValueAsString(new Customer(firstName, lastName, email));
    }
}
