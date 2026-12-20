package com.bookhub.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "specification")
public class Specification implements Serializable {

    //ATTRIBUTES

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specification_id")
    private int specificationId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private String name;

    @Column
    private String value;

    //CONSTRUCTORS

    public Specification() {
    }

    public Specification(Book book, String name, String value) {
        this.book = book;
        this.name = name;
        this.value = value;
    }

    //GETTERS & SETTERS

    public int getSpecificationId() {
        return specificationId;
    }

    public void setSpecificationId(int specificationId) {
        this.specificationId = specificationId;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}