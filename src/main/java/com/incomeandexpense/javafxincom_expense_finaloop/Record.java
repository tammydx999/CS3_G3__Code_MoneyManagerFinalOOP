package com.incomeandexpense.javafxincom_expense_finaloop;

import java.time.LocalDate;
import java.io.Serializable;



public class Record implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String recordTitle;
	private double recordAmount;
	private LocalDate date;
	private String recordNote;
	
	private Category category;
	private Type type;
	
	
	public Record(String recordTitle, Category category, double recordAmount, LocalDate date, Type type, String recordNote) {
		this.recordTitle = recordTitle;
		this.recordAmount = recordAmount;
		this.date = date;
		this.recordNote = recordNote;
		this.category = category;
		this.type = type;
	}
	
	public String getTitle() {
		return this.recordTitle;
	}
	public double getAmount() {return this.recordAmount;}
	public LocalDate getDate() {return this.date;}
	public String getNote() {return this.recordNote;}
	
	public Category getCategory() {return this.category;}
	public Type getType() {return this.type;}
}
