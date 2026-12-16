package com.library.entity;

public class Book {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private int stock;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
 // master 分支写的版本：支持指定数量借阅
    public boolean borrowBook(int num){
        if(stock >= num && num > 0){
            stock -= num;
            return true;
        }
        return false;
    }

}
