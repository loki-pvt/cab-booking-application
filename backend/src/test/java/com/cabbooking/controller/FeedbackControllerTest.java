package com.cabbooking.controller;

import com.cabbooking.dto.FeedbackDTO;
import com.cabbooking.model.Feedback;
import com.cabbooking.service.FeedbackService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.cabbooking.controller.FeedbackController;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeedbackController.class)
@AutoConfigureMockMvc(addFilters = false) 
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedbackService feedbackService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSubmitFeedback() throws Exception {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setCustomerId(1L);
        dto.setCustomerName("Alice");
        dto.setCustomerEmail("alice@example.com");
        dto.setFeedback("Great service");

        Mockito.when(feedbackService.saveFeedback(Mockito.any(FeedbackDTO.class)))
                .thenReturn(null); // service returns Feedback, but controller ignores it

        mockMvc.perform(post("/api/feedback/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Feedback submitted successfully."));
    }

    @Test
    void testGetAllFeedback() throws Exception {
        Feedback f1 = new Feedback();
        f1.setCustomerName("Alice");
        Feedback f2 = new Feedback();
        f2.setCustomerName("Bob");

        List<Feedback> feedbackList = Arrays.asList(f1, f2);
        Mockito.when(feedbackService.getAllFeedbacks()).thenReturn(feedbackList);

        mockMvc.perform(get("/api/feedback/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].customerName").value("Alice"));
    }
}
