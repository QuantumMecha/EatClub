package com.eatclub.demo.controller;

import com.eatclub.demo.exception.ClientVisibleException;
import com.eatclub.demo.model.ActiveDeal;
import com.eatclub.demo.model.PeakTimeResponse;
import com.eatclub.demo.service.DealsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eatclub.demo.service.TimeService;

@WebMvcTest(DealsController.class)
class DealsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DealsService dealsService;

    @MockitoBean
    private TimeService timeService;

    @Test
    void getActiveDeals_returnsDeals() throws Exception {
        var deal = new ActiveDeal()
                .restaurantObjectId(UUID.fromString("DEA567C5-F64C-3C03-FF00-E3B24909BE00"))
                .restaurantName("Masala Kitchen")
                .restaurantOpen("3:00pm")
                .restaurantClose("9:00pm")
                .discount("50")
                .dineIn(ActiveDeal.DineInEnum.FALSE)
                .lightning(ActiveDeal.LightningEnum.TRUE);
        when(dealsService.getActiveDeals("15:00")).thenReturn(List.of(deal));

        mockMvc.perform(get("/deals/active").param("timeOfDay", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deals[0].restaurantName").value("Masala Kitchen"))
                .andExpect(jsonPath("$.deals[0].discount").value("50"))
                .andExpect(jsonPath("$.deals[0].dineIn").value("false"))
                .andExpect(jsonPath("$.deals[0].lightning").value("true"));
    }

    @Test
    void getActiveDeals_invalidTimeOfDay_returns400() throws Exception {
        mockMvc.perform(get("/deals/active").param("timeOfDay", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getActiveDeals_upstreamFailure_returns500() throws Exception {
        when(dealsService.getActiveDeals(any())).thenThrow(new ClientVisibleException("Upstream error"));

        mockMvc.perform(get("/deals/active").param("timeOfDay", "15:00"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getPeakDealTime_returnsPeakWindow() throws Exception {
        var peak = new PeakTimeResponse().peakTimeStart("18:00").peakTimeEnd("21:00");
        when(dealsService.getPeakDealTime()).thenReturn(peak);

        mockMvc.perform(get("/deals/peak"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peakTimeStart").value("18:00"))
                .andExpect(jsonPath("$.peakTimeEnd").value("21:00"));
    }

    @Test
    void getPeakDealTime_upstreamFailure_returns500() throws Exception {
        when(dealsService.getPeakDealTime()).thenThrow(new ClientVisibleException("Upstream error"));

        mockMvc.perform(get("/deals/peak"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }
}
