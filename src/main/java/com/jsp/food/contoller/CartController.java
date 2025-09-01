package com.jsp.food.contoller;


import com.jsp.food.CartService;
import com.jsp.food.entity.Cart;
import com.jsp.food.entity.Meal;
import com.jsp.food.repository.CartRepository;
import com.jsp.food.repository.MealRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartRepository cartRepo;

    @Autowired
    private MealRepository mealRepo;

    @Autowired
    private CartService cartService;

    // Add item to cart
    @PostMapping("/add")
    public String addToCart(@RequestParam Long mealId, HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        String customerName = (String) session.getAttribute("customerName");

        Meal meal = mealRepo.findById(mealId).orElse(null);
        if (meal == null) return "redirect:/customer/home";

        Cart cart = new Cart();
        cart.setCustomerId(customerId);
        cart.setCustomerName(customerName);
        cart.setMealId(meal.getId());
        cart.setMealName(meal.getMealName());
        cart.setMealPrice(meal.getMealPrice());
        cart.setQuantity(1);

        cartRepo.save(cart);
        return "redirect:/cart/view";
    }

    // View cart
    @GetMapping("/view")
    public String viewCart(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("customerId");
        List<Cart> cartItems = cartRepo.findByCustomerId(customerId);

        double total = cartItems.stream()
                .mapToDouble(item -> item.getMealPrice() * item.getQuantity())
                .sum();

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "cart"; 
    }

    // ✅ Update quantity (AJAX call)
    @PostMapping("/updateQty")
    @ResponseBody
    public String updateQty(@RequestParam Long mealId,
                            @RequestParam int quantity,
                            HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        cartService.updateCartItem(customerId, mealId, quantity);
        return "OK";
    }

    // ✅ Remove an item
    @PostMapping("/remove")
    public String removeCartItem(@RequestParam("mealId") Long mealId,
                                 HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        cartService.removeCartItem(customerId, mealId);
        return "redirect:/cart/view";  // redirect to cart page again
    }
    @GetMapping("/cart")
    public String showCart(Model model) {
        double totalAmount = 1200.50; // 👉 replace with real calculation
        model.addAttribute("totalAmount", totalAmount);
        return "cart";
    }

    @GetMapping("/payment")
    public String showPaymentPage(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login"; // redirect if not logged in
        }

        // fetch cart items for this customer
        List<Cart> cartItems = cartRepo.findByCustomerId(customerId);

        // calculate total
        double cartTotal = cartItems.stream()
                .mapToDouble(item -> item.getMealPrice() * item.getQuantity())
                .sum();

        // send to payment.html
        model.addAttribute("totalAmount", cartTotal);

        return "payment"; // loads payment.html
    }

}
