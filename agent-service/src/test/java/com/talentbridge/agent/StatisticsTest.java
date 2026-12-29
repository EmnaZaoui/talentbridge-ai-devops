package com.talentbridge.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.talentbridge.agent.service.impl.StatisticsServiceImpl;
import org.junit.jupiter.api.Test;

class StatisticsTest {

    @Test
    void percentageIsDeterministic() {
        StatisticsServiceImpl service = new StatisticsServiceImpl();
        assertEquals(33.3, service.percentage(1, 3));
        assertEquals(0, service.percentage(1, 0));
    }
}