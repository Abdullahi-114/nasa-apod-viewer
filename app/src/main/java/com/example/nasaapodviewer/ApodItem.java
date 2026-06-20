package com.example.nasaapodviewer;

/**
 * Model class that represents one NASA APOD image.
 */
public class ApodItem {

    private long id;
    private String date;
    private String title;
    private String url;
    private String hdUrl;
    private String explanation;
    private String notes;

    public ApodItem() {
    }

    public ApodItem(String date, String title, String url,
                    String hdUrl, String explanation) {
        this(date, title, url, hdUrl, explanation, "");
    }

    public ApodItem(String date, String title, String url,
                    String hdUrl, String explanation, String notes) {
        this.date = date;
        this.title = title;
        this.url = url;
        this.hdUrl = hdUrl;
        this.explanation = explanation;
        this.notes = notes;
    }

    public ApodItem(long id, String date, String title, String url,
                    String hdUrl, String explanation) {
        this(id, date, title, url, hdUrl, explanation, "");
    }

    public ApodItem(long id, String date, String title, String url,
                    String hdUrl, String explanation, String notes) {
        this.id = id;
        this.date = date;
        this.title = title;
        this.url = url;
        this.hdUrl = hdUrl;
        this.explanation = explanation;
        this.notes = notes;
    }

    public long getId() { return id; }

    public void setId(long id) { this.id = id; }

    public String getDate() { return date; }

    public void setDate(String date) { this.date = date; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getUrl() { return url; }

    public void setUrl(String url) { this.url = url; }

    public String getHdUrl() { return hdUrl; }

    public void setHdUrl(String hdUrl) { this.hdUrl = hdUrl; }

    public String getExplanation() { return explanation; }

    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getNotes() { return notes; }

    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return date + " - " + title;
    }
}
