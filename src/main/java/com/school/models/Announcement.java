package com.school.models;

public class Announcement {
    private final String title;
    private final String message;
    private final String targetClass;
    private final String priority;
    private final String authorName;
    private final String timestamp;

    public Announcement(String title, String message, String targetClass, String priority, String authorName, String timestamp) {
        this.title = title;
        this.message = message;
        this.targetClass = targetClass;
        this.priority = priority;
        this.authorName = authorName;
        this.timestamp = timestamp;
    }

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTargetClass() { return targetClass; }
    public String getPriority() { return priority; }
    public String getAuthorName() { return authorName; }
    public String getTimestamp() { return timestamp; }
}