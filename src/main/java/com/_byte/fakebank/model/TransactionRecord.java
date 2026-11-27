package com._byte.fakebank.model;

public class TransactionRecord {

	private String transactionRef;
	private String status;
	private String fdAccountNumber;
	private String reason;

	public String getTransactionRef() {
		return transactionRef;
	}

	public void setTransactionRef(String transactionRef) {
		this.transactionRef = transactionRef;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFdAccountNumber() {
		return fdAccountNumber;
	}

	public void setFdAccountNumber(String fdAccountNumber) {
		this.fdAccountNumber = fdAccountNumber;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public TransactionRecord(String transactionRef, String status, String fdAccountNumber, String reason) {
		super();
		this.transactionRef = transactionRef;
		this.status = status;
		this.fdAccountNumber = fdAccountNumber;
		this.reason = reason;
	}

	public TransactionRecord() {
		super();
	}

}
