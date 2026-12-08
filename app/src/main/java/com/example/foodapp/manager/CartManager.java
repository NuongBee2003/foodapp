package com.example.foodapp.manager;

import com.example.foodapp.model.Cart;
import com.example.foodapp.model.MealDetail;

import java.util.ArrayList;
import java.util.List;

import io.paperdb.Paper;

public class CartManager {
    private static CartManager instance;
    private List<Cart> cartList;
    private String currentUserId;

    private CartManager() {
        // Private constructor
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<Cart> getCart(String userId) {
        if (cartList == null || !userId.equals(currentUserId)) {
            currentUserId = userId;
            cartList = Paper.book().read(userId + "cart", new ArrayList<>());
        }
        if (cartList == null) {
            cartList = new ArrayList<>();
        }
        return cartList;
    }

    public void addToCart(String userId, MealDetail meal, int amount) {
        getCart(userId); // Ensure loaded and synced with userId

        boolean found = false;
        for (Cart c : cartList) {
            if (c.getMealDetail().getId() == meal.getId()) {
                c.setAmount(amount);
                found = true;
                break;
            }
        }

        if (!found) {
            Cart cart = new Cart();
            cart.setMealDetail(meal);
            cart.setAmount(amount);
            cartList.add(cart);
        }

        saveCart(userId);
    }

    public void updateQuantity(String userId, int index, int amount) {
         getCart(userId);
         if (index >= 0 && index < cartList.size()) {
             if (amount <= 0) {
                 cartList.remove(index);
             } else {
                 cartList.get(index).setAmount(amount);
             }
             saveCart(userId);
         }
    }

    public void saveCart(String userId) {
        Paper.book().write(userId + "cart", cartList);
    }

    public void clearCart(String userId) {
        if (cartList != null) {
            cartList.clear();
        }
        Paper.book().delete(userId + "cart");
    }
}
