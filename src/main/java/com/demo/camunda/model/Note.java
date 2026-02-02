package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;

/**
 * TMForum Note - Representa uma nota ou comentário no ticket
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Note {
    
    private String id;
    private String author;
    private String text;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime date;
    
    public Note() {}
    
    public Note(String author, String text) {
        this.author = author;
        this.text = text;
        this.date = OffsetDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public OffsetDateTime getDate() { return date; }
    public void setDate(OffsetDateTime date) { this.date = date; }
}
