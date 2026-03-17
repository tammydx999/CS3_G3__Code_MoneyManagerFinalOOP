package com.incomeandexpense.javafxincom_expense_finaloop;

public enum Type {
	INCOME("Income", "📥"),
	EXPENSE("Expense", "📤");
	
	private final String dislayName;
	private final String icon;
	
	Type(String displayName ,String icon){
		this.dislayName = displayName;
		this.icon = icon;
	}
	
	public String getDisplayName() {return this.dislayName;}
	public String getIcon() {return this.icon;}
	
	@Override
	public String toString() {
		return icon + " " + dislayName;
	}
}
