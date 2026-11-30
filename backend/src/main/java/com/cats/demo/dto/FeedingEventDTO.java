package com.cats.demo.dto;

/** One live feeding-notification push over SSE: which cat, and the already-formatted line to show. */
public class FeedingEventDTO {

    private final String catName;
    private final String line;

    public FeedingEventDTO(String catName, String line) {
        this.catName = catName;
        this.line = line;
    }

    public String getCatName() {
        return catName;
    }

    public String getLine() {
        return line;
    }
}
