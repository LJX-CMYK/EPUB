package com.example.demo.service.impl;
import com.example.demo.repository.BookMapper;
import com.example.demo.entity.Booktable;
import com.example.demo.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {
    private final BookMapper bookMapper;
    public BookServiceImpl(BookMapper bookMapper)
    {
        this.bookMapper = bookMapper;
    }
    @Override
    @Transactional
    public Booktable registerBook(Booktable booktable)
    {
        try {
            if (bookMapper.existsByBookname(booktable.getBookname()) == 0) {
                bookMapper.insertBook(booktable);
                return booktable;
            }
            return null;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw e;
        }
    }
    @Override
    public List<Booktable> getAllBooks()
    {
        return bookMapper.findAllBook();
    }
    @Override
    public boolean existsByBookname(String bookname)
    {
        return bookMapper.existsByBookname(bookname)>0;
    }
    @Override
    public List<Booktable> getBooktableByBookname(String bookname)
    {
        return bookMapper.findBooktableByBookname(bookname);
    }
    @Override
    public List<Booktable> getBooktablesByBookname(String bookname)
    {
        return bookMapper.findBooktablesByBookname(bookname);
    }
    @Override
    public Optional<String> getUrlByBookname(String bookname)
    {
        return bookMapper.findUrlByBookname(bookname);
    }
    @Override
    public Optional<String> getTxtByBookname(String bookname)
    {
        return bookMapper.findTxtByBookname(bookname);
    }
    @Transactional
    public  void deleteBooktableByBookname (String bookname )
    {
        bookMapper.deleteBooktableByBookname(bookname);
    }
    @Transactional
    public void UpdateBookByBookname(String bookname,String newbookname,String url,String bookdata,String txt)
    {
        bookMapper.UpdateBookByBookname(bookname,newbookname,url,bookdata,txt);
    }
}