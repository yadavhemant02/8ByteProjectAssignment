package com._byte.configuration;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

	@Bean
	public RestClient bankRestClient(@Value("${deposit.bank.base-url}") String baseUrl,
			@Value("${deposit.bank.connect-timeout-ms}") int connectTimeoutMs,
			@Value("${deposit.bank.read-timeout-ms}") int readTimeoutMs) {

		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(connectTimeoutMs);
		factory.setReadTimeout(readTimeoutMs);

		return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
	}
}
