package com.jsp.food;


import com.jsp.food.entity.Cart;
import com.jsp.food.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    // ✅ Get all cart items for a customer
    public List<Cart> getCartItems(Long customerId) {
        return cartRepository.findByCustomerId(customerId);
    }

    // ✅ Update quantity of a meal in cart
    public void updateCartItem(Long customerId, Long mealId, int quantity) {
        List<Cart> cartItems = cartRepository.findByCustomerId(customerId);
        for (Cart item : cartItems) {
            if (item.getMealId().equals(mealId)) {
                item.setQuantity(quantity);
                cartRepository.save(item);
                return;
            }
        }
    }

    // ✅ Remove a meal from cart
    public void removeCartItem(Long customerId, Long mealId) {
        List<Cart> cartItems = cartRepository.findByCustomerId(customerId);
        for (Cart item : cartItems) {
            if (item.getMealId().equals(mealId)) {
                cartRepository.delete(item);
                return;
            }
        }
    }
}
