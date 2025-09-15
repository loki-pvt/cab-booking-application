package com.cabbooking.service;

import com.cabbooking.dto.FeedbackDTO;
import com.cabbooking.model.Feedback;
import com.cabbooking.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback saveFeedback(FeedbackDTO feedbackDTO) {
        Feedback feedback = new Feedback();
        feedback.setCustomerId(feedbackDTO.getCustomerId());
        feedback.setCustomerName(feedbackDTO.getCustomerName());
        feedback.setCustomerEmail(feedbackDTO.getCustomerEmail());
        feedback.setFeedback(feedbackDTO.getFeedback());
        feedback.setFeedbackTime(LocalDateTime.now());

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }
}
