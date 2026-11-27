package com._byte.fakebank.model.request;

public class CreateDepositRequest {

	private String customerRef;
	private String sourceAccount;
	private Long amount;
	private Integer tenureMonths;

	public String getCustomerRef() {
		return customerRef;
	}

	public void setCustomerRef(String customerRef) {
		this.customerRef = customerRef;
	}

	public String getSourceAccount() {
		return sourceAccount;
	}

	public void setSourceAccount(String sourceAccount) {
		this.sourceAccount = sourceAccount;
	}

	public Long getAmount() {
		return amount;
	}

	public void setAmount(Long amount) {
		this.amount = amount;
	}

	public Integer getTenureMonths() {
		return tenureMonths;
	}

	public void setTenureMonths(Integer tenureMonths) {
		this.tenureMonths = tenureMonths;
	}

	public CreateDepositRequest() {
		super();
	}

	public CreateDepositRequest(String customerRef, String sourceAccount, Long amount, Integer tenureMonths) {
		super();
		this.customerRef = customerRef;
		this.sourceAccount = sourceAccount;
		this.amount = amount;
		this.tenureMonths = tenureMonths;
	}

}
