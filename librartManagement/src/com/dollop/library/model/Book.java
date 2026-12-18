package com.dollop.library.model;

import com.dollop.library.exception.InvalidBookDataException;

public class Book {

	private int id;
	private String isbn;
	private String title;
	private String author;
	private String category;
	private int totalCopies;
	private int availableCopies;
    
	public Book(String isbn, String title, String author, String category,int totalCopies) {
		this.isbn = isbn;
		this.title = title;
        this.author = author;
        this.category = category;
        setTotalCopies(totalCopies);      
        this.availableCopies = totalCopies;
	}
	 public Book(int id, String isbn, String title, String author, String category, int totalCopies, int availableCopies) {
	        this.id = id;
	        this.isbn = isbn;
	        this.title = title;
	        this.author = author;
	        this.category = category;
	        this.totalCopies = totalCopies;
	        this.availableCopies = availableCopies;
	    }
	 public void setTotalCopies(int totalCopies) {
		    if (totalCopies <= 0) {
		        throw new InvalidBookDataException("Total copies must be greater than 0.");
		    }
		    this.totalCopies = totalCopies;
		}

	 public int getId() {
		 return id;
	 }
	 public void setId(int id) {
		 this.id = id;
	 }
	 public String getIsbn() {
		 return isbn;
	 }
	 public void setIsbn(String isbn) {
		 this.isbn = isbn;
	 }
	 public String getTitle() {
		 return title;
	 }
	 public void setTitle(String title) {
		 this.title = title;
	 }
	 public String getAuthor() {
		 return author;
	 }
	 public void setAuthor(String author) {
		 this.author = author;
	 }
	 public String getCategory() {
		 return category;
	 }
	 public void setCategory(String category) {
		 this.category = category;
	 }
	 public int getAvailableCopies() {
		 return availableCopies;
	 }
	 public void setAvailableCopies(int availableCopies) {
		 this.availableCopies = availableCopies;
	 }
	 public int getTotalCopies() {
		// TODO Auto-generated method stub
		return totalCopies;
	 }
	 
}