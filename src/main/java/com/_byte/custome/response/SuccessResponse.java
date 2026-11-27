package com._byte.custome.response;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@ComponentScan
public final class SuccessResponse {

	SuccessResponse() {
		super();
	}

	public static ResponseEntity<Object> successResponseModel(HttpStatus status, Object object) {
		Map<String, Object> data = new HashMap<>();
		data.put("result", object);
		data.put("status", status.value());
		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Type", "Application/json");
		return new ResponseEntity<>(data, headers, status.value());
	}

}
