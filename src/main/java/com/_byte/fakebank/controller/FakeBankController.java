package com._byte.fakebank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com._byte.fakebank.model.request.CreateFdRequest;
import com._byte.fakebank.services.FakeBankServices;

@RestController
@RequestMapping("/fake-bank")
public class FakeBankController {

	private FakeBankServices fakeBankServices;

	public FakeBankController(FakeBankServices fakeBankServices) {
		this.fakeBankServices = fakeBankServices;
	}

	@PostMapping("/fd")
	public ResponseEntity<?> createFd(@RequestBody CreateFdRequest request) {
		return this.fakeBankServices.generateRecord(request);
	}

	@GetMapping("/transactions/{transactionRef}")
	public ResponseEntity<?> getTransaction(@PathVariable String transactionRef) {
		return this.fakeBankServices.checkTranscationByRef(transactionRef);
	}

	@GetMapping("/get")
	public int get() {
		return this.fakeBankServices.get();
	}
}
