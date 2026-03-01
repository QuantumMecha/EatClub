package com.eatclub.demo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DealsController.class)
class DealsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getActiveDeals_returnsNotImplemented() throws Exception {
        mockMvc.perform(get("/deals/active").param("timeOfDay", "12:00"))
                .andExpect(status().isNotImplemented());
    }

}
