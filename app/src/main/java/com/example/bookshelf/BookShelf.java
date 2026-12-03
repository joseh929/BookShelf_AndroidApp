package com.example.bookshelf;

public class BookShelf {
    private int id;
    private String title;
    private String author;
    private int year_published;
    private boolean available;

    public BookShelf(int id, String title, String author, int year_published, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year_published = year_published;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear_published() {
        return year_published;
    }
    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return id + " | " + title + " | " + author + " | " + year_published + " | " + available;
    }
}
