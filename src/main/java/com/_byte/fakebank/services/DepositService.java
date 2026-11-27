package com._byte.fakebank.services;

import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com._byte.custome.response.SuccessResponse;
import com._byte.fakebank.model.request.CreateDepositRequest;
import com._byte.fakebank.model.request.CreateFdRequest;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class DepositService {

	private final long minAmount;
	private RestClient restClient;

	public DepositService(@Value("${deposit.min-amount}") long minAmount, RestClient restClient) {
		this.minAmount = minAmount;
		this.restClient = restClient;
	}

	public String generateTransactionRef(String clientId, String idempotencyKey) {
		String seed = clientId + ":" + idempotencyKey;
		UUID uuid = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
		String hex = uuid.toString().replace("-", "");
		return "FD" + hex.substring(0, 18);
	}

	@CircuitBreaker(name = "bankApi", fallbackMethod = "createFallback")
	public ResponseEntity<Object> createDeposit(String clientId, String idempotencyKey, CreateDepositRequest req) {
		String txRef = generateTransactionRef(clientId, idempotencyKey);

		ResponseEntity<Object> existing = restClient.get().uri("/transactions/{transactionRef}", txRef).retrieve()
				.onStatus(status -> status.value() == 404, (request, response) -> {
				}).toEntity(Object.class);
		if (existing.getStatusCode() == HttpStatus.OK) {
			return existing;
		}

		if (req.getAmount() < minAmount) {
			return SuccessResponse.successResponseModel(HttpStatus.NOT_ACCEPTABLE,
					Map.of("code", "MIN_AMOUNT_NOT_MET", "message", "Minimum deposit amount is " + minAmount,
							"minAmount", minAmount, "requestedAmount", req.getAmount()));
		}

		CreateFdRequest bankReq = new CreateFdRequest(txRef, req.getCustomerRef(), req.getSourceAccount(),
				req.getAmount(), req.getTenureMonths());
		return restClient.post().uri("/fd").contentType(MediaType.APPLICATION_JSON).body(bankReq).retrieve()
				.toEntity(Object.class);

	}

	@CircuitBreaker(name = "bankApi", fallbackMethod = "statusFallback")
	public ResponseEntity<Object> getMyDetails(String transactionRef) {
		try {
			return restClient.get().uri("/transactions/{transactionRef}", transactionRef).retrieve()
					.onStatus(status -> status.value() == 404, (request, response) -> {
					}).toEntity(Object.class);
		} catch (Exception e) {
			return SuccessResponse.successResponseModel(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	private ResponseEntity<Object> statusFallback(String ref, Throwable t) {
		if (t instanceof CallNotPermittedException || t instanceof HttpServerErrorException
				|| t instanceof ResourceAccessException) {

			Map<String, Object> body = Map.of("reasonCode", "BANK_UNAVAILABLE", "message", "Bank system is unavailable",
					"rejectType", "SOFT", "transactionRef", ref, "errors", List.of());
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
		}
		throw new RuntimeException(t);
	}

	private ResponseEntity<Object> createFallback(String clientId, String idempotencyKey, CreateDepositRequest req,
			Throwable t) {

		System.out.println("Fallback method called:- " + t);

		String txRef = generateTransactionRef(clientId, idempotencyKey);
		String maskedAccount = maskAccount(req.getSourceAccount());

		if (hasCause(t, SocketTimeoutException.class)) {
			Map<String, Object> pendingBody = new LinkedHashMap<>();
			pendingBody.put("transactionRef", txRef);
			pendingBody.put("status", "PENDING");
			pendingBody.put("fdAccountNumber", null);
			pendingBody.put("reasonCode", null);
			pendingBody.put("maskedSourceAccount", maskedAccount);
			pendingBody.put("message", "Bank response timed out. Transaction status is pending.");
			return ResponseEntity.status(HttpStatus.ACCEPTED).body(pendingBody);
		}

		if (hasCause(t, CallNotPermittedException.class) || hasCause(t, HttpServerErrorException.class)
				|| hasCause(t, ResourceAccessException.class) || hasCause(t, RestClientException.class)) {
			Map<String, Object> errorBody = new LinkedHashMap<>();
			errorBody.put("reasonCode", "BANK_UNAVAILABLE");
			errorBody.put("message", "Bank system is unavailable");
			errorBody.put("rejectType", "SOFT");
			errorBody.put("transactionRef", txRef);
			errorBody.put("errors", List.of());
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorBody);
		}
		throw new RuntimeException(t);
	}

	private boolean hasCause(Throwable throwable, Class<? extends Throwable> exceptionType) {
		while (throwable != null) {
			if (exceptionType.isInstance(throwable)) {
				return true;
			}
			throwable = throwable.getCause();
		}
		return false;
	}

	private String maskAccount(String account) {
		if (account == null || account.length() < 4) {
			return "XXXX";
		}
		return "X".repeat(account.length() - 4) + account.substring(account.length() - 4);
	}

}
