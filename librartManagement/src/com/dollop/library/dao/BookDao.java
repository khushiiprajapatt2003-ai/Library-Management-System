
package com.dollop.library.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.dollop.library.model.Book;

public interface BookDao {

    boolean addBook(Book book) throws SQLException;

  
    List<Book> getAllBooks() throws SQLException;

    
    List<Book> searchBooks(String keyword) throws SQLException;

    
    boolean updateCopies(int bookId, int newTotalCopies)
            throws SQLException;

   
    boolean deleteBook(int bookId) throws SQLException;

  
    int getIssuedCopies(int bookId) throws SQLException;

   
    boolean hasActiveIssues(int bookId) throws SQLException;


    List<Map<String, Object>> getCategorySummary()
            throws SQLException;
}
