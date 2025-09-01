package com.jsp.food.contoller;


import com.jsp.food.entity.Customer;
import com.jsp.food.entity.Meal;
import com.jsp.food.repository.CustomerRepository;
import com.jsp.food.repository.MealRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private MealRepository mealRepository;

    // Show registration form
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    // Handle registration
    @PostMapping("/register")
    public String registerCustomer(@RequestParam String name,
                                   @RequestParam String email,
                                   @RequestParam String number,
                                   @RequestParam String password) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPhone(number);

        // Encode the password consistently (NOT random each time)
        String encodedPassword = Base64.getEncoder().encodeToString(password.getBytes());
        customer.setPassword(encodedPassword);

        customerRepository.save(customer);
        return "redirect:/customer/login";
    }

    // Show login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "customerlogin";
    }

    // Handle login
    @PostMapping("/login")
    public String loginCustomer(@RequestParam String email,
                                @RequestParam String password,
                                Model model,
                                HttpSession session) {
        String encodedPassword = Base64.getEncoder().encodeToString(password.getBytes());

        Customer customer = customerRepository.findByEmailAndPassword(email, encodedPassword);

        if (customer != null) {
            // ✅ Save customer info in session
            session.setAttribute("customerId", customer.getId());
            session.setAttribute("customerName", customer.getName());

            // Load meals
            List<Meal> meals = mealRepository.findAll();
            model.addAttribute("meals", meals);
            model.addAttribute("customerName", customer.getName());

            return "customerHome"; // now it will open home page
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "customerlogin";
        }
    }
    
    // ✅ Show customer home (list of meals to order)
 // ✅ Show customer home (list of meals to order)
    @GetMapping("/home")
    public String customerHome(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/customer/login"; // if not logged in
        }

        List<Meal> meals = mealRepository.findAll();
        model.addAttribute("meals", meals);
        model.addAttribute("customerName", session.getAttribute("customerName"));

        return "customerHome";
    }
    
    
    
    
    
    

    
    
    
    
    
    
    
    
    
    // Load payment page
    @GetMapping("/payment")
    public String paymentPage(Model model) {
        // (later we can add total amount from cart)
        return "payment"; // looks for payment.html in templates/
    }

    // Handle payment submission
    @PostMapping("/processPayment")
    public String processPayment(@RequestParam("paymentMethod") String paymentMethod, Model model) {

        String message;

        switch (paymentMethod) {
            case "card":
                message = "You selected Credit/Debit Card Payment.";
                break;
            case "upi":
                message = "You selected UPI Payment.";
                break;
            case "netbanking":
                message = "You selected Net Banking.";
                break;
            case "cod":
                message = "You selected Cash on Delivery.";
                break;
            default:
                message = "Invalid payment option.";
        }

        model.addAttribute("paymentMessage", message);

        // ✅ For now redirect to a simple confirmation page (or order summary)
        return "payment-success"; // create payment-success.html
    }
}