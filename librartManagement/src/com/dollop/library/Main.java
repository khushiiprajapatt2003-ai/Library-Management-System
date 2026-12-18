
package com.dollop.library;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

import com.dollop.library.model.Book;
import com.dollop.library.model.IssueRecord;
import com.dollop.library.service.LibraryService;
import com.dollop.library.exception.BookOutOfStockException;
import com.dollop.library.exception.InvalidBookDataException;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryService service = new LibraryService();

    public static void main(String[] args) {

        int choice;

       
        System.out.println("       LIBRARYDESK MANAGEMENT SYSTEM");
       

        do {

            displayMenu();

            try {
                System.out.print("Enter your choice: ");
                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {

                    case 1:
                        addBook();
                        break;

                    case 2:
                        viewAllBooks();
                        break;

                    case 3:
                        searchBooks();
                        break;

                    case 4:
                        updateCopies();
                        break;

                    case 5:
                        deleteBook();
                        break;

                    case 6:
                        issueBook();
                        break;

                    case 7:
                        returnBook();
                        break;

                    case 8:
                        viewIssuedBooks();
                        break;

                    case 9:
                        categorySummary();
                        break;

                    case 0:
                        System.out.println(
                                "\nThank you for using LibraryDesk!");
                        break;

                    default:
                        System.out.println(
                                "Invalid choice! Please select 0 to 9.");
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Error: Please enter a valid numeric choice.");

                choice = -1;

            } catch (InvalidBookDataException |
                     BookOutOfStockException e) {

                System.out.println("Error: " + e.getMessage());

                choice = -1;

            } catch (SQLException e) {

                System.out.println(
                        "Database Error: " + e.getMessage());

                choice = -1;

            } catch (Exception e) {

                System.out.println(
                        "Unexpected Error: " + e.getMessage());

                choice = -1;
            }

            System.out.println();

        } while (choice != 0);

        sc.close();
    }

    // Display Menu
    private static void displayMenu() {

       
        System.out.println("1. Add New Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Books by Keyword");
        System.out.println("4. Update Book Copies");
        System.out.println("5. Delete Book");
        System.out.println("6. Issue Book to Student");
        System.out.println("7. Return Book & Calculate Fine");
        System.out.println("8. View Issued & Overdue Books");
        System.out.println("9. Category Summary Report");
        System.out.println("0. Exit");
  
    }

    // Option 1: Add New Book
    private static void addBook() throws SQLException {

        System.out.println("\n ADD NEW BOOK ");

        System.out.print("Enter ISBN: ");
        String isbn = sc.nextLine().trim();

        System.out.print("Enter Book Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine().trim();

        System.out.print("Enter Category: ");
        String category = sc.nextLine().trim();

        System.out.print("Enter Total Copies: ");
        int copies = Integer.parseInt(sc.nextLine().trim());

        Book book = new Book(
                isbn, title, author, category, copies);

        boolean result = service.addBook(book);

        if (result) {
            System.out.println("Book added successfully!");
        } else {
            System.out.println("Unable to add book.");
        }
    }

    // Option 2: View All Books
    private static void viewAllBooks() throws SQLException {

        System.out.println("\nALL BOOKS ");

        List<Book> books = service.getAllBooks();

        printBooks(books);
    }

    // Option 3: Search Books
    private static void searchBooks() throws SQLException {

        System.out.println("\n SEARCH BOOKS ");

        System.out.print("Enter keyword: ");
        String keyword = sc.nextLine().trim();

        List<Book> books = service.searchBooks(keyword);

        printBooks(books);
    }

    // Option 4: Update Copies
    private static void updateCopies() throws SQLException {

        System.out.println("\n UPDATE BOOK COPIES ");

        System.out.print("Enter Book ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Enter New Total Copies: ");
        int copies = Integer.parseInt(sc.nextLine().trim());

        boolean result = service.updateCopies(id, copies);

        if (result) {
            System.out.println("Book copies updated successfully!");
        } else {
            System.out.println("Book ID not found.");
        }
    }

    // Option 5: Delete Book
    private static void deleteBook() throws SQLException {

        System.out.println("\n DELETE BOOK ");

        System.out.print("Enter Book ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        boolean result = service.deleteBook(id);

        if (result) {
            System.out.println("Book deleted successfully!");
        } else {
            System.out.println("Book ID not found.");
        }
    }

    // Option 6: Issue Book
    private static void issueBook() throws SQLException {

        System.out.println("\n ISSUE BOOK ");

        System.out.print("Enter Book ID: ");
        int bookId = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Enter Student Name: ");
        String studentName = sc.nextLine().trim();

        boolean result = service.issueBook(bookId, studentName);

        if (result) {
            System.out.println("Book issued successfully!");
            System.out.println("Issue Date: " + LocalDate.now());
            System.out.println(
                    "Due Date: " + LocalDate.now().plusDays(7));
        }
    }

    // Option 7: Return Book
    private static void returnBook() throws SQLException {

        System.out.println("\n RETURN BOOK");

        System.out.print("Enter Issue ID: ");
        int issueId = Integer.parseInt(sc.nextLine().trim());

        double fine = service.returnBook(issueId);

        System.out.println("Book returned successfully!");
        System.out.println("Fine Amount: Rs. " + fine);
    }

    // Option 8: View Issued and Overdue Books
    private static void viewIssuedBooks() throws SQLException {

        System.out.println("\n-ISSUED & OVERDUE BOOKS ");

        List<IssueRecord> records = service.getAllIssued();

        if (records.isEmpty()) {
            System.out.println("No issued books found.");
            return;
        }

        System.out.printf(
                "%-10s %-10s %-20s %-15s %-15s %-15s%n",
                "Issue ID", "Book ID", "Student Name",
                "Issue Date", "Due Date", "Status");

       
        for (IssueRecord record : records) {

            boolean overdue =
                    record.getDueDate().isBefore(LocalDate.now());

            String status = overdue ? "[OVERDUE]" : "ISSUED";

            System.out.printf(
                    "%-10d %-10d %-20s %-15s %-15s %-15s%n",
                    record.getIssueId(),
                    record.getBookId(),
                    record.getStudentName(),
                    record.getIssueDate(),
                    record.getDueDate(),
                    status
            );
        }
    }

    // Option 9: Category Summary
    private static void categorySummary() throws SQLException {

        System.out.println("\n- CATEGORY SUMMARY REPORT");

        List<Map<String, Object>> summary =
                service.getCategorySummary();

        if (summary.isEmpty()) {
            System.out.println("No category records found.");
            return;
        }

        System.out.printf(
                "%-20s %-15s %-15s %-15s%n",
                "Category", "Book Titles",
                "Total Copies", "Available");

        

        for (Map<String, Object> data : summary) {

            System.out.printf(
                    "%-20s %-15d %-15d %-15d%n",
                    data.get("category"),
                    ((Number) data.get("book_count")).intValue(),
                    ((Number) data.get("total_copies")).intValue(),
                    ((Number) data.get("available_copies")).intValue()
            );
        }
    }

    // Common Method: Print Books
    private static void printBooks(List<Book> books) {

        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.printf(
                "%-5s %-18s %-22s %-18s %-15s %-12s%n",
                "ID", "ISBN", "Title",
                "Author", "Category", "Available/Total");

       

        for (Book book : books) {

            System.out.printf(
                    "%-5d %-18s %-22s %-18s %-15s %-12s%n",
                    book.getId(),
                    book.getIsbn(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getAvailableCopies() + "/" +
                            book.getTotalCopies()
            );
        }
    }
}
