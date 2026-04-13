package com.example.demo.service;
import com.example.demo.entity.Booktable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Booktable registerBook(Booktable booktable);
    List<Booktable> getAllBooks();
    Optional<String> getUrlByBookname(String bookname);
    Optional<String> getTxtByBookname(String bookname);
    List<Booktable> getBooktableByBookname(String bookname);
    void deleteBooktableByBookname(String bookname);
    boolean existsByBookname(String bookname);
    List<Booktable> getBooktablesByBookname(String bookname);
    void UpdateBookByBookname(String bookname,String newbookname,  String url,  String bookdata,  String txt);
}