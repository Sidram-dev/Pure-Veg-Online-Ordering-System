package com.jsp.food.contoller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentController {

	@PostMapping("/processPayment")
	public String processPayment(
	        @RequestParam String paymentMethod,
	        @RequestParam double amount,
	        Model model) {
	    
	    // You can save payment info to DB if needed
	    model.addAttribute("amount", amount);
	    model.addAttribute("method", paymentMethod);
	    return "payment-success"; // payment-success.html
	}
    
    
}
