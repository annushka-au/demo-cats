package com.cats.demo.dto;

import java.util.List;

/**
 * The right-side notification panel's content for one researcher, rendered
 * from notification/feeding-summary-template.properties: a greeting, then
 * two parts - cats fed in the last 24h, and cats not fed in the last 24h.
 */
public class FeedingSummaryDTO {

    private final String greeting;
    private final String fedHeader;
    private final List<String> fedLines;
    private final String fedEmptyMessage;
    private final String notFedHeader;
    private final List<String> notFedLines;
    private final String notFedEmptyMessage;

    public FeedingSummaryDTO(String greeting, String fedHeader, List<String> fedLines, String fedEmptyMessage,
                              String notFedHeader, List<String> notFedLines, String notFedEmptyMessage) {
        this.greeting = greeting;
        this.fedHeader = fedHeader;
        this.fedLines = fedLines;
        this.fedEmptyMessage = fedEmptyMessage;
        this.notFedHeader = notFedHeader;
        this.notFedLines = notFedLines;
        this.notFedEmptyMessage = notFedEmptyMessage;
    }

    public String getGreeting() {
        return greeting;
    }

    public String getFedHeader() {
        return fedHeader;
    }

    public List<String> getFedLines() {
        return fedLines;
    }

    public String getFedEmptyMessage() {
        return fedEmptyMessage;
    }

    public String getNotFedHeader() {
        return notFedHeader;
    }

    public List<String> getNotFedLines() {
        return notFedLines;
    }

    public String getNotFedEmptyMessage() {
        return notFedEmptyMessage;
    }
}
