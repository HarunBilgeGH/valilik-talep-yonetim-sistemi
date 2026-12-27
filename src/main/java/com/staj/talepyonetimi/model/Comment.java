package com.staj.talepyonetimi.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    protected Comment() {}
    private String text;
    @ManyToOne
    private User author;
    private LocalDateTime createdAt;

    public Comment(
        String id,
        String text,
        User author,
        LocalDateTime createdAt
    ) {
        this.id = id;
        this.text = text;
        this.author = author;
        this.createdAt = createdAt;
    }
    public String getId() {
        return this.id; 
    }
    public void setId(String id) {
            this.id=id;
        }
    public String getText() {
        return this.text;
    }
    public User getAuthor() {
        return this.author;
    }
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }
    public boolean isWrittenBy(String userId) {
        return this.author != null 
            && this.author.getId() != null 
            && userId != null
            && this.author.getId().equals(userId);
    }
}
