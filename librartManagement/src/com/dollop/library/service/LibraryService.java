
package com.dollop.library.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import com.dollop.library.config.DBConnection;
import com.dollop.library.dao.BookDao;
import com.dollop.library.dao.IssueDao;
import com.dollop.library.dao.impl.BookDaoImpl;
import com.dollop.library.dao.impl.IssueDaoImpl;
import com.dollop.library.exception.BookOutOfStockException;
import com.dollop.library.exception.InvalidBookDataException;
import com.dollop.library.model.Book;
import com.dollop.library.model.IssueRecord;

public class LibraryService {

    private final BookDao bookDao;
    private final IssueDao issueDao;

    // Fine per day
    private static final double FINE_PER_DAY = 10.0;

    // Constructor
    public LibraryService() {
        this.bookDao = new BookDaoImpl();
        this.issueDao = new IssueDaoImpl();
    }

  
    public boolean addBook(Book book) throws SQLException {

        if (book == null) {
            throw new InvalidBookDataException("Book cannot be empty.");
        }

        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new InvalidBookDataException("ISBN is required.");
        }

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new InvalidBookDataException("Book title is required.");
        }

        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new InvalidBookDataException("Author name is required.");
        }

        if (book.getCategory() == null || book.getCategory().trim().isEmpty()) {
            throw new InvalidBookDataException("Category is required.");
        }

        if (book.getTotalCopies() <= 0) {
            throw new InvalidBookDataException(
                    "Total copies must be greater than zero.");
        }

        return bookDao.addBook(book);
    }

   
    public List<Book> getAllBooks() throws SQLException {
        return bookDao.getAllBooks();
    }

    public List<Book> searchBooks(String keyword) throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new InvalidBookDataException(
                    "Please enter a search keyword.");
        }

        return bookDao.searchBooks(keyword.trim());
    }

   
    
    
    public boolean updateCopies(int bookId, int newTotalCopies)
            throws SQLException {

        if (bookId <= 0) {
            throw new InvalidBookDataException("Invalid Book ID.");
        }

        if (newTotalCopies <= 0) {
            throw new InvalidBookDataException(
                    "Total copies must be greater than zero.");
        }

        int issuedCopies = bookDao.getIssuedCopies(bookId);

        if (newTotalCopies < issuedCopies) {
            throw new InvalidBookDataException(
                    "New total copies cannot be less than issued copies.");
        }

        return bookDao.updateCopies(bookId, newTotalCopies);
    }

    // 5. Delete Book
    public boolean deleteBook(int bookId) throws SQLException {

        if (bookId <= 0) {
            throw new InvalidBookDataException("Invalid Book ID.");
        }

        if (bookDao.hasActiveIssues(bookId)) {
            throw new InvalidBookDataException(
                    "Cannot delete book. Some copies are still issued.");
        }

        return bookDao.deleteBook(bookId);
    }

    // 6. Issue Book to Student
    public boolean issueBook(int bookId, String studentName)
            throws SQLException {

        if (bookId <= 0) {
            throw new InvalidBookDataException("Invalid Book ID.");
        }

        if (studentName == null || studentName.trim().isEmpty()) {
            throw new InvalidBookDataException(
                    "Student name cannot be empty.");
        }

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Decrease available copies only if stock is available
            String sql = "UPDATE books "
                    + "SET available_copies = available_copies - 1 "
                    + "WHERE id = ? AND available_copies > 0";

            int updatedRows;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, bookId);
                updatedRows = ps.executeUpdate();
            }

            if (updatedRows == 0) {
                throw new BookOutOfStockException(
                        "Book not found or no copies available.");
            }

            // Issue date and due date
            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(7);

            IssueRecord record = new IssueRecord(
                    bookId,
                    studentName.trim(),
                    issueDate,
                    dueDate,
                    "ISSUED"
            );

            // Save issue record
            boolean result = issueDao.createRecord(con, record);

            if (!result) {
                throw new SQLException("Unable to create issue record.");
            }

            // Save both operations together
            con.commit();

            return true;

        } catch (SQLException | RuntimeException e) {

            if (con != null) {
                con.rollback();
            }

            throw e;

        } finally {

            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    // 7. Return Book and Calculate Fine
    public double returnBook(int issueId) throws SQLException {

        if (issueId <= 0) {
            throw new InvalidBookDataException("Invalid Issue ID.");
        }

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Find issue record
            IssueRecord record = issueDao.getIssueById(con, issueId);

            if (record == null) {
                throw new InvalidBookDataException(
                        "Issue record not found.");
            }

            if (!"ISSUED".equalsIgnoreCase(record.getStatus())) {
                throw new InvalidBookDataException(
                        "This book has already been returned.");
            }

            LocalDate today = LocalDate.now();
            LocalDate dueDate = record.getDueDate();

            // Calculate overdue days
            long overdueDays = ChronoUnit.DAYS.between(dueDate, today);

            if (overdueDays < 0) {
                overdueDays = 0;
            }

            // Calculate fine
            double fineAmount = overdueDays * FINE_PER_DAY;

            // Update issue record
            boolean returned = issueDao.returnBook(
                    con,
                    issueId,
                    "RETURNED",
                    today,
                    fineAmount
            );

            if (!returned) {
                throw new SQLException("Unable to return book.");
            }

            // Increase available copies
            boolean stockUpdated = issueDao.increaseBookStock(
                    con,
                    record.getBookId()
            );

            if (!stockUpdated) {
                throw new SQLException(
                        "Unable to update available book stock.");
            }

            // Save both operations
            con.commit();

            return fineAmount;

        } catch (SQLException | RuntimeException e) {

            if (con != null) {
                con.rollback();
            }

            throw e;

        } finally {

            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    // 8. View Issued and Overdue Books
    public List<IssueRecord> getAllIssued() throws SQLException {

        try (Connection con = DBConnection.getConnection()) {
            return issueDao.getAllIssued(con);
        }
    }

    // 9. Category Summary Report
    public List<Map<String, Object>> getCategorySummary()
            throws SQLException {

        return bookDao.getCategorySummary();
    }
}



// 1. Add New Book
// 2. View All Books
// 3. Search Books
// 4. Update Book Copies