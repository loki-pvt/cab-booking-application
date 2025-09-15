package com.cabbooking.service;

import com.cabbooking.dto.FeedbackDTO;
import com.cabbooking.model.Feedback;
import com.cabbooking.repository.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    void testSaveFeedback() {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setCustomerId(1L);
        dto.setCustomerName("Alice");
        dto.setCustomerEmail("alice@example.com");
        dto.setFeedback("Great service");

        Mockito.when(feedbackRepository.save(Mockito.any(Feedback.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        Feedback saved = feedbackService.saveFeedback(dto);
        assertEquals("Alice", saved.getCustomerName());
        assertEquals("Great service", saved.getFeedback());
        assertNotNull(saved.getFeedbackTime());
    }

    @Test
    void testGetAllFeedbacks() {
        Feedback f1 = new Feedback();
        f1.setCustomerName("Alice");
        Feedback f2 = new Feedback();
        f2.setCustomerName("Bob");

        Mockito.when(feedbackRepository.findAll()).thenReturn(Arrays.asList(f1, f2));

        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        assertEquals(2, feedbacks.size());
        assertEquals("Alice", feedbacks.get(0).getCustomerName());
    }
}
