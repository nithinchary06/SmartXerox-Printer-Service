package com.smartxerox.printer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class PrinterServiceApplication {
    public static void main(String[] args) { SpringApplication.run(PrinterServiceApplication.class, args); }
}
