package com.example.musicmarketplaceapp;

public class Listing {
    private int id;
    private int userId;
    private String title;
    private String description;
    private double price;
    private String imageUri;
    private String dateTime;
    private String category; // ✅ added

    public Listing(int id, int userId, String title, String description, double price,
                   String imageUri, String dateTime, String category) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.imageUri = imageUri;
        this.dateTime = dateTime;
        this.category = category;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImageUri() { return imageUri; }
    public String getDateTime() { return dateTime; }
    public String getCategory() { return category; }
}
