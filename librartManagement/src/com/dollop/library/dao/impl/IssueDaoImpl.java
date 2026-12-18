
package com.dollop.library.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import com.dollop.library.dao.IssueDao;
import com.dollop.library.model.IssueRecord;

public class IssueDaoImpl implements IssueDao {

    // 1. Create Issue Record
    @Override
    public boolean createRecord(Connection con, IssueRecord record)
            throws SQLException {

        String sql = "INSERT INTO issue_records "
                + "(book_id, student_name, issue_date, due_date, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, record.getBookId());
            ps.setString(2, record.getStudentName());
            ps.setDate(3, Date.valueOf(record.getIssueDate()));
            ps.setDate(4, Date.valueOf(record.getDueDate()));
            ps.setString(5, record.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // 2. Get All Issued Books Using INNER JOIN
    @Override
    public List<IssueRecord> getAllIssued(Connection con)
            throws SQLException {

        List<IssueRecord> records = new ArrayList<>();

        String sql = "SELECT "
        		+ "i.id,"
        		+ " i.book_id, "
        		+ "i.student_name, "
                + "i.issue_date, "
                + "i.due_date, i.return_date, "
                + "i.fine_amount, i.status "
                + "FROM issue_records i "
                + "INNER JOIN books b ON i.book_id = b.id "
                + "WHERE i.status = 'ISSUED' "
                + "ORDER BY i.due_date";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Date returnDate = rs.getDate("return_date");

                IssueRecord record = new IssueRecord(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getString("student_name"),
                        rs.getDate("issue_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate(),
                        returnDate == null
                                ? null
                                : returnDate.toLocalDate(),
                        rs.getDouble("fine_amount"),
                        rs.getString("status")
                );

                records.add(record);
            }
        }

        return records;
    }

    // 3. Find Issue By ID
    @Override
    public IssueRecord getIssueById(Connection con, int issueId)
            throws SQLException {

        String sql = "SELECT * FROM issue_records WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, issueId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Date returnDate = rs.getDate("return_date");

                    return new IssueRecord(
                            rs.getInt("id"),
                            rs.getInt("book_id"),
                            rs.getString("student_name"),
                            rs.getDate("issue_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            returnDate == null
                                    ? null
                                    : returnDate.toLocalDate(),
                            rs.getDouble("fine_amount"),
                            rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

    // 4. Return Book
    @Override
    public boolean returnBook(Connection con, int issueId,
            String status, java.time.LocalDate returnDate,
            double fineAmount) throws SQLException {

        String sql = "UPDATE issue_records "
                + "SET status = ?, return_date = ?, fine_amount = ? "
                + "WHERE id = ? AND status = 'ISSUED'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setDate(2, Date.valueOf(returnDate));
            ps.setDouble(3, fineAmount);
            ps.setInt(4, issueId);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Increase Available Book Stock
    @Override
    public boolean increaseBookStock(Connection con, int bookId)
            throws SQLException {

        String sql = "UPDATE books "
                + "SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            return ps.executeUpdate() > 0;
        }
    }
}
