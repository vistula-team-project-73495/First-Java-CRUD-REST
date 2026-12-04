package com.example.firstjavacrudrest.controller;

import com.example.firstjavacrudrest.dto.CustomerStatistics;
import com.example.firstjavacrudrest.service.CustomerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/statistics")
public class CustomerStatisticsController {

    private final CustomerService customerService;
    private final String contributorStudentId;

    public CustomerStatisticsController(
            CustomerService customerService,
            @Value("${partner.student-id}") String contributorStudentId) {
        this.customerService = customerService;
        this.contributorStudentId = contributorStudentId;
    }

    @GetMapping
    public CustomerStatistics getStatistics() {
        return new CustomerStatistics(customerService.count(), contributorStudentId);
    }
}
