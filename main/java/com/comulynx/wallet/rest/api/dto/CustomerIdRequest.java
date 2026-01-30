package com.comulynx.wallet.rest.api.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerIdRequest {
	@NotBlank
	private String customerId;

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
}
