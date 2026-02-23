package com.example.msoutlook.dto;

public class MailMessageDto {

    private String id;
    private String subject;
    private String from;
    private String receivedDateTime;
    private String bodyPreview;
    private boolean isRead;

    public MailMessageDto() {}

    public MailMessageDto(String id, String subject, String from,
                          String receivedDateTime, String bodyPreview, boolean isRead) {
        this.id = id;
        this.subject = subject;
        this.from = from;
        this.receivedDateTime = receivedDateTime;
        this.bodyPreview = bodyPreview;
        this.isRead = isRead;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }

    public String getReceivedDateTime() { return receivedDateTime; }
    public void setReceivedDateTime(String receivedDateTime) { this.receivedDateTime = receivedDateTime; }

    public String getBodyPreview() { return bodyPreview; }
    public void setBodyPreview(String bodyPreview) { this.bodyPreview = bodyPreview; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}
