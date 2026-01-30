package com.comulynx.wallet.rest.api.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
	@NotBlank
	private String customerId;

	@NotBlank
	private String pin;

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}
}
