
package com.dollop.library.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.dollop.library.model.IssueRecord;

public interface IssueDao {

   
    boolean createRecord(Connection con, IssueRecord record)
            throws SQLException;

 
    List<IssueRecord> getAllIssued(Connection con)
            throws SQLException;

   
    IssueRecord getIssueById(Connection con, int issueId)
            throws SQLException;

   
    boolean returnBook(Connection con, int issueId,
            String status, java.time.LocalDate returnDate,
            double fineAmount) throws SQLException;

    boolean increaseBookStock(Connection con, int bookId)
            throws SQLException;

}
// 1. Create new issue record
// 2. Get all issued books with book details
// 3. Find issue record by ID
// 4. Update issue status and return details
// 5. Increase available book copies