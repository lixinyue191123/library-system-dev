package com.library.service;

import com.library.entity.Book;
import com.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // 查询全部图书
    public List<Book> findAllBook() {
        return bookRepository.findAll();
    }

    // 根据id查图书
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    // 新增/修改图书
    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    // 删除图书
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
}
