package com.fatihgumussoy.api.models;

public class Book {
    public Integer id;
    public String title;
    public String description;
    public Integer pageCount;
    public String excerpt;
    public String publishDate;

    public Book(){}

    public Book(Integer id, String title, String description, Integer pageCount, String excerpt, String publishDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.pageCount = pageCount;
        this.excerpt = excerpt;
        this.publishDate = publishDate;
    }
}
