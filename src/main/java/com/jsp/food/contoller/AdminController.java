package com.jsp.food.contoller;  // fixed typo

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;

import org.hibernate.query.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jsp.food.AdminService;
import com.jsp.food.entity.Meal;
import com.jsp.food.repository.MealRepository;

import jakarta.persistence.criteria.Path;
import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
	   
	    private AdminService adminService;
	    private MealRepository mealRepository;
	    
	    
	    @Autowired
	    public AdminController(AdminService adminService, MealRepository mealRepository) {
	        this.adminService = adminService;
	        this.mealRepository = mealRepository;
	    }
	
	  // Home page
	
	    // Home page → show meals dynamically
	    @GetMapping("/")
	    public String loadHome(Model model) {
	        List<Meal> meals = mealRepository.findAll();
	        model.addAttribute("meals", meals);
	        return "foodHome"; // Thymeleaf template
	    }
    
    // Register page
    
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register"; // register.html
    }
    
    @PostMapping("/register")
    public String processRegister(@RequestParam String name,
                                  @RequestParam String email,
                                  @RequestParam String number,
                                  @RequestParam String password,
                                  HttpSession session) {
        // ✅ Generate 6-digit OTP
        int otp = new Random().nextInt(900000) + 100000;
        System.out.println("Generated OTP: " + otp);

        // ✅ Store OTP & user details in session
        session.setAttribute("otp", otp);
        session.setAttribute("userEmail", email);

        // Redirect to otp.html
        return "redirect:/otp";
    }

    @GetMapping("/otp")
    public String showOtpPage() {
        return "otp"; // otp.html
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam int otp, HttpSession session) {
        Integer savedOtp = (Integer) session.getAttribute("otp");

        if (savedOtp != null && savedOtp == otp) {
            // ✅ Mark user as verified
            session.setAttribute("isVerified", true);

            // ✅ Redirect to login page
            return "redirect:/login";
        } else {
            // ❌ Stay on OTP page with error message
            session.setAttribute("error", "❌ Invalid OTP! Try again.");
            return "redirect:/otp";
        }
    }
    
    @PostMapping("/resend-otp")
    @ResponseBody
    public String resendOtp(HttpSession session) {
        // Generate new OTP
        int newOtp = new Random().nextInt(900000) + 100000;
        session.setAttribute("otp", newOtp);

        // Print OTP in console (simulate sending via SMS/email)
        System.out.println("🔄 Resent OTP: " + newOtp);

        return "A new OTP has been generated and sent. Please check the console for testing.";
    }    
    
    
    // 🔑 LOGIN PAGE
    @GetMapping("/login")
    public String showLoginPage(Model model, HttpSession session) {
        // Show error message if present
        String error = (String) session.getAttribute("error");
        if (error != null) {
            model.addAttribute("error", error);
            session.removeAttribute("error");
        }
        return "login"; // returns login.html
    }

 // ✅ LOGIN PAGE

    @PostMapping("/login")
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session) {
        String savedPassword = (String) session.getAttribute("adminPassword");

        if (savedPassword == null) {
            savedPassword = "prabhu"; // default
        }

        if ("admin@prb".equals(email) && savedPassword.equals(password)) {
            session.setAttribute("admin", true);
            return "redirect:/admin-dashboard"; // ✅ Always redirect on success
        } else {
            session.setAttribute("error", "Invalid Email or Password!");
            return "redirect:/login"; // stays on login only if wrong
        }
    }


    // Forgot Password
   
    
 // Admin Dashboard page
    @GetMapping("/admin-dashboard")
    public String showAdminDashboard(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return "redirect:/login"; // prevent direct access
        }
        return "admin-dashboard"; // admin-dashboard.html
    }
    
    // logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // clear all session data
        return "redirect:/login"; // back to login
    }
    
    // Show Add Meal Form
    @GetMapping("/add-meal")
    public String showAddMealForm() {
        return "add-meal";
    }

    // Handle Form Submission
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }
    

    // ✅ Add Meal
    @PostMapping("/add-meal")
    public String addMeal(@RequestParam("mealName") String mealName,
                          @RequestParam("mealPrice") Double mealPrice,
                          @RequestParam("mealImage") MultipartFile file,
                          @RequestParam("description") String description,
                          Model model) {
        try {
            Meal meal = adminService.saveMeal(mealName, mealPrice, file, description);
            model.addAttribute("success", "✅ Meal saved successfully: ");
        } catch (Exception e) {
            model.addAttribute("error", "❌ Error saving meal: " + e.getMessage());
        }

        // Reload all meals after saving
        model.addAttribute("meals", adminService.getAllMeals());

        return "add-meal"; // → loads admin-meal.html
    }

    @GetMapping("/view-meals")
    public String viewMeals(Model model) {
        List<Meal> meals = adminService.getAllMeals();
        model.addAttribute("meals", meals);
        return "view-meals"; // view-meals.html under templates
    }
    
 // Manage Meals → Show all meals
    @GetMapping("/manage-meals")
    public String manageMeals(Model model) {
        List<Meal> meals = adminService.getAllMeals(); // fetch all meals from DB
        model.addAttribute("meals", meals);
        return "view-meals"; // Thymeleaf template: view-meals.html
    }
    

    // 1. Load update form with existing data
    @GetMapping("/edit-meal/{id}")
    public String editMeal(@PathVariable int id, Model model) {
        model.addAttribute("meal", adminService.getMealById(id));
        return "update-meal";
    }
  
 // Update submit
    @PostMapping("/update-meal")
    public String updateMeal(
            @RequestParam("id") Long id,
            @RequestParam("mealName") String mealName,
            @RequestParam("mealPrice") Double mealPrice,
            @RequestParam("description") String description,
            @RequestParam(value = "mealImage", required = false) MultipartFile file,
            Model model) {

        try {
            adminService.updateMeal(id, mealName, mealPrice, description, file);
            model.addAttribute("success", "Meal updated successfully!");
        } catch (Exception e) {
            model.addAttribute("error", "Error updating meal: " + e.getMessage());
        }

        // Load all meals and return view-meal.html
        model.addAttribute("meals", adminService.getAllMeals());
        return "view-meals";
    }

 // Delete a meal by ID
    @GetMapping("/delete-meal/{id}")
    public String deleteMeal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteMeal(id); // call service method to delete
            redirectAttributes.addFlashAttribute("success", "✅ Meal deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "❌ Failed to delete meal: " + e.getMessage());
        }
        return "redirect:/view-meals"; // redirect back to meals list
    }
    
    @GetMapping(value = "/meal-image/{id}", produces = MediaType.IMAGE_JPEG_VALUE)
    @ResponseBody
    public byte[] getMealImage(@PathVariable int id) {
        Meal meal = adminService.getMealById(id);
        if (meal != null && meal.getMealImage() != null) {
            return meal.getMealImage();
        }
        return new byte[0]; // return empty if no image
    }
    
    
 // Show Forgot Password Page
    @GetMapping("/forget-password")
    public String showForgotPasswordPage() {
        return "forget"; // This loads forget.html
    }
    
    
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam("email") String email,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match!");
            return "redirect:/forget-password";
        }

        if ("admin@prb".equals(email)) {
            // ✅ Save new password in session
            session.setAttribute("adminPassword", newPassword);

            redirectAttributes.addFlashAttribute("success", "Password reset successfully! Login with new password.");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("error", "Email not found!");
            return "redirect:/forget-password";
        }
    }

   



}
