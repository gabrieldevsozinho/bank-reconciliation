package com.bank.reconciliation;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableBatchProcessing
public class BankReconciliationApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankReconciliationApplication.class, args);
    }
}
