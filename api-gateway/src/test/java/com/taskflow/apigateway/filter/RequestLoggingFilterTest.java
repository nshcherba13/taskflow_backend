package com.taskflow.apigateway.filter;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestLoggingFilterTest {

    @Test
    void shouldLogMethodPathAndStatus() throws Exception {
        RequestLoggingFilter filter = new RequestLoggingFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/tasks");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Logger logger = (Logger) LoggerFactory.getLogger(RequestLoggingFilter.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);

        try {
            FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(201);

            filter.doFilter(request, response, chain);

            assertTrue(
                    listAppender.list.stream()
                            .anyMatch(event ->
                                    event.getLevel() == Level.INFO &&
                                            event.getFormattedMessage().equals("POST /api/tasks -> 201")
                            )
            );
        } finally {
            logger.detachAppender(listAppender);
        }
    }
}
