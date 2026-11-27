package com._byte.fakebank.services;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com._byte.custome.response.SuccessResponse;
import com._byte.fakebank.model.TransactionRecord;
import com._byte.fakebank.model.request.CreateFdRequest;

@Service
public class FakeBankServices {

	public final ConcurrentHashMap<String, TransactionRecord> records = new ConcurrentHashMap<>();
	private final AtomicLong fdSequence = new AtomicLong(9000001234L);

	public ResponseEntity<Object> generateRecord(CreateFdRequest createdfdRequest) {
		try {

			if (records.containsKey(createdfdRequest.getTransactionRef())) {
				return SuccessResponse.successResponseModel(HttpStatus.CONFLICT,
						Map.of("code", "DUPLICATE_TRANSACTION"));
			}

			long amount = createdfdRequest.getAmount();
			if (amount == 500L) {
				return SuccessResponse.successResponseModel(HttpStatus.SERVICE_UNAVAILABLE,
						Map.of("code", "BANK_DOWN"));
			}
			if (amount == 13L) {
				return SuccessResponse.successResponseModel(HttpStatus.OK, Map.of("FAILED", "INSUFFICIENT_FUNDS"));
			}

			TransactionRecord newRecord = new TransactionRecord(createdfdRequest.getTransactionRef(), "SUCCESS",
					"FD" + fdSequence.getAndIncrement(), "just want to create");
			if (amount == 999L) {
				Thread.sleep(5000);
			}
			records.put(createdfdRequest.getTransactionRef(), newRecord);
			return SuccessResponse.successResponseModel(HttpStatus.OK, newRecord);

		} catch (Exception e) {
			return SuccessResponse.successResponseModel(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	public ResponseEntity<Object> checkTranscationByRef(String transactionRef) {
		try {
			if (records.containsKey(transactionRef)) {
				return SuccessResponse.successResponseModel(HttpStatus.OK, records.get(transactionRef));
			} else {
				return SuccessResponse.successResponseModel(HttpStatus.NOT_FOUND, Map.of("code", "NOT_FOUND"));
			}
		} catch (Exception e) {
			return SuccessResponse.successResponseModel(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	public int get() {
		return records.size();
	}

}
