package com.example.ginxav;

public class NewsArticle {
    private String title;
    private String description;
    private String imageUrl;
    private String newsUrl;
    private String publishedAt;

    public NewsArticle(String title, String description, String imageUrl, String newsUrl, String publishedAt) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.newsUrl = newsUrl;
        this.publishedAt = publishedAt;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getNewsUrl() { return newsUrl; }
    public String getPublishedAt() { return publishedAt; }


}
