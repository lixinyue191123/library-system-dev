package com.library.entity;

import java.math.BigDecimal;

public class Book {
    private Long id;
    private String bookName;
    private String author;
    private String isbn;
    private int stock;
    private BigDecimal price;

    // 构造器
    public Book(){}

    public Book(Long id, String bookName, String author, String isbn, int stock, BigDecimal price) {
        this.id = id;
        this.bookName = bookName;
        this.author = author;
        this.isbn = isbn;
        this.stock = stock;
        this.price = price;
    }

   
    // getter、setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    // 支持指定数量借阅
    public boolean borrowBook(int num){
        if(stock >= num && num > 0){
            stock -= num;
            return true;
        }
        return false;
    }

    // 一次借一本
    public boolean borrowBook(){
        if(stock > 0){
            stock--;
            return true;
        }
        return false;
    }
}