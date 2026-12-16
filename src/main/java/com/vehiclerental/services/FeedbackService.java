package com.vehiclerental.services;

import com.vehiclerental.dao.FeedbackDAO;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.models.Feedback;
import com.vehiclerental.utils.ValidationUtils;

import java.time.LocalDate;
import java.util.List;

public class FeedbackService {

    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    public Feedback submitFeedback(int customerId, int vehicleId, int rating, String comments) {
        if (customerId <= 0 || vehicleId <= 0) {
            throw new ValidationException("Both customer and vehicle must be selected.");
        }
        ValidationUtils.requireRating(rating);
        String cleanComments = ValidationUtils.requireNonBlank(comments, "Feedback comments");

        Feedback fb = new Feedback();
        fb.setCustomerId(customerId);
        fb.setVehicleId(vehicleId);
        fb.setRating(rating);
        fb.setComments(cleanComments);
        fb.setFeedbackDate(LocalDate.now());
        return feedbackDAO.save(fb);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackDAO.findAll();
    }

    public double getAverageRatingForVehicle(int vehicleId) {
        return feedbackDAO.getAverageRatingForVehicle(vehicleId);
    }
}