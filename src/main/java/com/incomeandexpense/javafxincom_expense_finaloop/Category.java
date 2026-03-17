package com.incomeandexpense.javafxincom_expense_finaloop;

public enum Category {
	
	FOOD("Food & Dining" , "🍔", Type.EXPENSE),
	TRANSPORT("Transport","🚗", Type.EXPENSE),
	SHOPING("Shopping","🛍", Type.EXPENSE),
	ENTERTAINMENT("Entertainment","🎞", Type.EXPENSE),
	UTILITIES("Utilities","💡", Type.EXPENSE),
	HEALTCARE("Healthcare","🏥", Type.EXPENSE),
	EDUCATION("Education","📚", Type.EXPENSE),
	OTHER_EXPENSE("Other Expense","📌", Type.EXPENSE),

	SALARY("Salary", "💰", Type.INCOME),
	BONUS("Bonus", "🎊", Type.INCOME),
	INVESTMENT("Investment", "📈", Type.INCOME),
	OTHER_INCOME("Other Income", "💵", Type.INCOME);
	
	private final String displayName;
	private final String icon;
	private final Type type;
	
	Category(String displayName, String icon, Type type){
		this.displayName = displayName;
		this.icon = icon;
		this.type = type;
		
	}
	
	public String getDisplayName() {return this.displayName;}
	public String getIcon() {return this.icon;}
	public Type getType() {return this.type;}
	
	@Override
	public String toString() {
		
		return icon + " " + displayName;
	}
}

