
package com.dollop.library.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.dollop.library.config.DBConnection;
import com.dollop.library.dao.BookDao;
import com.dollop.library.model.Book;

public class BookDaoImpl implements BookDao {

    // 1. Add New Book
    @Override
    public boolean addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books "
                + "(isbn, title, author, category, total_copies, available_copies) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getCategory());
            ps.setInt(5, book.getTotalCopies());
            ps.setInt(6, book.getTotalCopies());

            return ps.executeUpdate() > 0;
        }
    }

    // 2. View All Books
    @Override
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books ORDER BY id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("isbn"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("total_copies"),
                        rs.getInt("available_copies")
                );

                books.add(book);
            }
        }

        return books;
    }

    // 3. Search Books by Keyword
    @Override
    public List<Book> searchBooks(String keyword)
            throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books "
                + "WHERE title LIKE ? OR author LIKE ? OR category LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book(
                            rs.getInt("id"),
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("total_copies"),
                            rs.getInt("available_copies")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }

    // 4. Update Book Copies
    @Override
    public boolean updateCopies(int bookId, int newTotalCopies)
            throws SQLException {

        String sql = "UPDATE books SET total_copies = ?, "
                + "available_copies = available_copies + (? - total_copies) "
                + "WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, newTotalCopies);
            ps.setInt(2, newTotalCopies);
            ps.setInt(3, bookId);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Delete Book
    @Override
    public boolean deleteBook(int bookId) throws SQLException {

        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Get Issued Copies
    @Override
    public int getIssuedCopies(int bookId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM issue_records "
                + "WHERE book_id = ? AND status = 'ISSUED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // 7. Check Active Issues
    @Override
    public boolean hasActiveIssues(int bookId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM issue_records "
                + "WHERE book_id = ? AND status = 'ISSUED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // 8. Category Summary
    @Override
    public List<Map<String, Object>> getCategorySummary()
            throws SQLException {

        List<Map<String, Object>> summary = new ArrayList<>();

        String sql = "SELECT category, COUNT(*) AS book_count, "
                + "SUM(total_copies) AS total_copies, "
                + "SUM(available_copies) AS available_copies "
                + "FROM books GROUP BY category";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> data = new HashMap<>();

                data.put("category", rs.getString("category"));
                data.put("book_count", rs.getInt("book_count"));
                data.put("total_copies", rs.getInt("total_copies"));
                data.put("available_copies",
                        rs.getInt("available_copies"));

                summary.add(data);
            }
        }

        return summary;
    }
}
