package com.eatclub.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.eatclub.demo.model.ActiveDeal;
import com.eatclub.demo.model.PeakTimeResponse;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DealsServiceTest {

    @Autowired
    private DealsService dealsService;

    @Test
    void getActiveDeals_at3pm_returns5Deals() {
        List<ActiveDeal> deals = dealsService.getActiveDeals("15:00");
        assertEquals(5, deals.size());
    }

    @Test
    void getActiveDeals_at6pm_returns9Deals() {
        List<ActiveDeal> deals = dealsService.getActiveDeals("18:00");
        assertEquals(9, deals.size());
    }

    @Test
    void getActiveDeals_at9pm_returns4Deals() {
        List<ActiveDeal> deals = dealsService.getActiveDeals("21:00");
        assertEquals(4, deals.size());
    }

    @Test
    void getPeakDeals_returns6to9() {
        PeakTimeResponse peak = dealsService.getPeakDealTime();
        assertEquals("18:00", peak.getPeakTimeStart());
        assertEquals("21:00", peak.getPeakTimeEnd());
    }
}
