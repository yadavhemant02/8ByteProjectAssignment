package com._byte.deposit.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com._byte.fakebank.model.request.CreateDepositRequest;
import com._byte.fakebank.services.DepositService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/deposits")
public class DepositController {

	private final DepositService depositService;

	public DepositController(DepositService depositService) {
		this.depositService = depositService;
	}

	@PostMapping
	public ResponseEntity<Object> createDeposit(
			@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
			@RequestHeader(value = "X-Client-Id", required = false) String clientId,
			@Valid @RequestBody CreateDepositRequest request) {
		return depositService.createDeposit(clientId, idempotencyKey, request);

	}

	@GetMapping("/{transactionRef}")
	public ResponseEntity<Object> getmytranscation(@PathVariable("transactionRef") String transactionRef) {
		return this.depositService.getMyDetails(transactionRef);
	}
}
