package com.jsp.food;

import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;

import com.jsp.food.entity.Meal;
import com.jsp.food.repository.MealRepository;

import ch.qos.logback.core.model.Model;

@Service
public class AdminService {
	
    @Autowired
    private MealRepository mealRepository;
    
    // store message in session
    public void setHomeMessage(HttpSession session, String message) {
        session.setAttribute("homeMessage", message);
    }

    // retrieve message from session
    public String getHomeMessage(HttpSession session) {
        Object msg = session.getAttribute("homeMessage");
        if (msg != null) {
            return msg.toString();
        }
        return "Welcome to Prabhu's Pure Veg Food Court 🌱"; // default message
    }

    // clear session message
    public void clearMessage(HttpSession session) {
        session.removeAttribute("homeMessage");
    }
    
    public int generateOtp() {
        return new Random().nextInt(900000) + 100000; // 6-digit OTP
    }
    
    

    public Meal saveMeal(String mealName, Double mealPrice, MultipartFile file, String description) throws Exception {
        Meal meal = new Meal();
        meal.setMealName(mealName);
        meal.setMealPrice(mealPrice);
        meal.setDescription(description);

        // Save image as byte[] (if you store in DB)
        if (file != null && !file.isEmpty()) {
            meal.setMealImage(file.getBytes());
        }

        // Now save into DB
        return mealRepository.save(meal);
    }
    
    private String saveImage1(MultipartFile file) throws IOException {
        String folder = "uploads/";
        File dir = new File(folder);
        if (!dir.exists()) dir.mkdirs(); // create folder if missing

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File f = new File(folder + filename);
        file.transferTo(f);
        return filename;
    }

    
    
	public List<Meal> getAllMeals() {
		// TODO Auto-generated method stub
		 return mealRepository.findAll();
	}
	
	// Fetch meal by ID
	public Meal getMealById(int id) {
	    return mealRepository.findById((long) id).orElse(null);
	}

	// Update meal
	public void updateMeal(Long id, String mealName, Double mealPrice, String description, MultipartFile mealImage) throws IOException {
	    Meal meal = mealRepository.findById(id)
	            .orElseThrow(() -> new IllegalArgumentException("Meal not found with id: " + id));

	    meal.setMealName(mealName);
	    meal.setMealPrice(mealPrice);
	    meal.setDescription(description);

	    if (mealImage != null && !mealImage.isEmpty()) {
	        meal.setMealImage(mealImage.getBytes()); // store uploaded file bytes
	    }

	    mealRepository.save(meal);
	}




	// Reuse your image save logic
	private String saveImage(MultipartFile file) throws IOException {
	    String folder = "uploads/";
	    String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	    File f = new File(folder + filename);
	    file.transferTo(f);
	    return filename;
	}
	
	// Delete meal by ID
	public void deleteMeal(Long id) {
	    mealRepository.deleteById(id);
	}

	public Object findById(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	
 


}
