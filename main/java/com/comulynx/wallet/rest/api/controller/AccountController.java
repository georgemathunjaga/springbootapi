package com.comulynx.wallet.rest.api.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.comulynx.wallet.rest.api.dto.CustomerIdRequest;
import com.comulynx.wallet.rest.api.exception.ResourceNotFoundException;
import com.comulynx.wallet.rest.api.model.Account;
import com.comulynx.wallet.rest.api.repository.AccountRepository;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
	private static final Logger logger = LoggerFactory.getLogger(AccountController.class);

	@Autowired
	private AccountRepository accountRepository;

	@GetMapping("/")
	public List<Account> getAllAccount() {
		return accountRepository.findAll();
	}

	
	@PostMapping("/balance")
	public ResponseEntity<?> getAccountBalanceByCustomerIdAndAccountNo(@Valid @RequestBody CustomerIdRequest request)
			throws ResourceNotFoundException {
		String customerId = request.getCustomerId();
		Account account = accountRepository.findAccountByCustomerId(customerId)
				.orElseThrow(() -> new ResourceNotFoundException("Account does not exist"));

		java.util.Map<String, Object> response = new java.util.HashMap<>();
		response.put("balance", account.getBalance());
		response.put("accountNo", account.getAccountNo());
		return ResponseEntity.ok(response);
	}
}
