package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends MongoRepository<Book, String> {
    List<Book> findByTitleContainingIgnoreCaseAndIsActiveTrue(String title);
    List<Book> findByAuthorContainingIgnoreCaseAndIsActiveTrue(String author);
    List<Book> findByCategoryAndIsActiveTrue(String category);
    List<Book> findByIsActiveTrue();
}
