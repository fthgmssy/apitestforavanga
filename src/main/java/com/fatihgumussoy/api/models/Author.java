package com.fatihgumussoy.api.models;

public class Author {
    public Integer id;
    public Integer idBook;
    public String firstName;
    public String lastName;

    public Author(){}

    public Author(Integer id, Integer idBook, String firstName, String lastName) {
        this.id = id;
        this.idBook = idBook;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
