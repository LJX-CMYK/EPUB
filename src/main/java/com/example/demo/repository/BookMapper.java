package com.example.demo.repository;
import com.example.demo.entity.Booktable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Optional;

@Mapper
public interface BookMapper
{
    List<Booktable> findAllBook();

    int insertBook(@Param("book") Booktable booktable);

   int existsByBookname(@Param("bookname") String bookname);

    Optional<String> findUrlByBookname(@Param("bookname") String bookname);

    Optional<String> findTxtByBookname(@Param("bookname") String bookname);

    List<Booktable> findBooktableByBookname(@Param("bookname") String bookname);

    List<Booktable> findBooktablesByBookname(@Param("bookname") String bookname);

    int deleteBooktableByBookname(@Param("bookname") String bookname);

    int UpdateBookByBookname(@Param("bookname") String bookname,
                             @Param("newbookname") String newbookname,
                             @Param("url") String url,
                             @Param("bookdata") String bookdata,
                             @Param("txt") String txt);
}