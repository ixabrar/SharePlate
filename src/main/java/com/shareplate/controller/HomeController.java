package com.shareplate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }

    @GetMapping("/login")
    public String login() {
        return "forward:/login.html";
    }

    @GetMapping("/register")
    public String register() {
        return "forward:/register.html";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/dashboard.html";
    }

    @GetMapping("/donations")
    public String donations() {
        return "forward:/donations.html";
    }

    @GetMapping("/create-donation")
    public String createDonation() {
        return "forward:/create-donation.html";
    }

    @GetMapping("/my-donations")
    public String myDonations() {
        return "forward:/my-donations.html";
    }

    @GetMapping("/my-requests")
    public String myRequests() {
        return "forward:/my-requests.html";
    }
}