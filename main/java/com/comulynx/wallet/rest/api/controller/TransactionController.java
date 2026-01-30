package com.comulynx.wallet.rest.api.controller;

import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import com.comulynx.wallet.rest.api.dto.CustomerIdRequest;
import com.comulynx.wallet.rest.api.dto.SendMoneyRequest;
import com.comulynx.wallet.rest.api.exception.ResourceNotFoundException;
import com.comulynx.wallet.rest.api.model.Account;
import com.comulynx.wallet.rest.api.model.Transaction;
import com.comulynx.wallet.rest.api.repository.AccountRepository;
import com.comulynx.wallet.rest.api.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
	private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

	@Autowired
	private TransactionRepository transactionRepository;
	@Autowired
	private AccountRepository accountRepository;
	@GetMapping("/")
	public List<Transaction> getAllTransaction() {
		return transactionRepository.findAll();
	}
	

	/**
	 * Get Last 100 Transactions By CustomerId
	 * 
	 * @param request
	 * @return
	 * @throws ResourceNotFoundException
	 */
	@PostMapping(value = "/last-100-transactions", consumes = { MediaType.APPLICATION_JSON_VALUE},produces = { MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<?> getLast100TransactionsByCustomerId(@Valid @RequestBody CustomerIdRequest request)
			throws ResourceNotFoundException {
		String customerId = request.getCustomerId();
		accountRepository.findAccountByCustomerId(customerId)
				.orElseThrow(() -> new ResourceNotFoundException("Account does not exist"));

		List<Transaction> last100Transactions = transactionRepository
				.getLastTransactionsByCustomerId(customerId, PageRequest.of(0, 100));

		return ResponseEntity.ok(last100Transactions);
	}

	@PostMapping(value = "/send-money", consumes = { MediaType.APPLICATION_JSON_VALUE},produces = { MediaType.APPLICATION_JSON_VALUE})
	@Transactional
	public ResponseEntity<?> doSendMoneyTransaction(@Valid @RequestBody SendMoneyRequest request) throws ResourceNotFoundException {
		Random rand = new Random();

		String customerId = request.getCustomerId();
		String accountFrom = request.getAccountFrom();
		String accountTo = request.getAccountTo();
		double amount = request.getAmount();

		if (accountFrom.equals(accountTo)) {
			java.util.Map<String, Object> response = new java.util.HashMap<>();
			response.put("response_status", false);
			response.put("response_message", "Account From and Account To cannot be the same");
			return ResponseEntity.badRequest().body(response);
		}

		Account senderAccount = accountRepository.findAccountByAccountNo(accountFrom)
				.orElseThrow(() -> new ResourceNotFoundException("Account " + accountFrom + " NOT found"));

		if (!senderAccount.getCustomerId().equals(customerId)) {
			java.util.Map<String, Object> response = new java.util.HashMap<>();
			response.put("response_status", false);
			response.put("response_message", "Invalid customerId for sender account");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
		}

		Account beneficiaryAccount = accountRepository.findAccountByAccountNo(accountTo)
				.orElseThrow(() -> new ResourceNotFoundException("Account " + accountTo + " NOT found"));

		if (senderAccount.getBalance() < amount) {
			java.util.Map<String, Object> response = new java.util.HashMap<>();
			response.put("response_status", false);
			response.put("response_message", "Insufficient funds");
			return ResponseEntity.badRequest().body(response);
		}

		double senderNewBalance = senderAccount.getBalance() - amount;
		double beneficiaryNewBalance = beneficiaryAccount.getBalance() + amount;

		senderAccount.setBalance(senderNewBalance);
		beneficiaryAccount.setBalance(beneficiaryNewBalance);
		accountRepository.save(senderAccount);
		accountRepository.save(beneficiaryAccount);

		String debitTransactionId = "TRN" + rand.nextInt(100000) + 1000;
		String creditTransactionId = "TRN" + rand.nextInt(100000) + 1001;

		Long createdAt = System.currentTimeMillis();

		Transaction transactionDebit = new Transaction();
		transactionDebit.setTransactionId(debitTransactionId);
		transactionDebit.setCustomerId(customerId);
		transactionDebit.setAccountNo(senderAccount.getAccountNo());
		transactionDebit.setAmount(amount);
		transactionDebit.setBalance(senderNewBalance);
		transactionDebit.setTransactionType("FT");
		transactionDebit.setDebitOrCredit("Debit");
		transactionDebit.setCreatedAt(createdAt);
		transactionRepository.save(transactionDebit);

		Transaction transactionCredit = new Transaction();
		transactionCredit.setTransactionId(creditTransactionId);
		transactionCredit.setCustomerId(beneficiaryAccount.getCustomerId());
		transactionCredit.setAccountNo(beneficiaryAccount.getAccountNo());
		transactionCredit.setAmount(amount);
		transactionCredit.setBalance(beneficiaryNewBalance);
		transactionCredit.setTransactionType("FT");
		transactionCredit.setDebitOrCredit("Credit");
		transactionCredit.setCreatedAt(createdAt);
		transactionRepository.save(transactionCredit);

		java.util.Map<String, Object> response = new java.util.HashMap<>();
		response.put("response_status", true);
		response.put("response_message", "Transaction Successful");
		return ResponseEntity.ok(response);
	}

	/**
	 * Should return last 5 transactions from the database
	 * 
	 * @param request
	 * @return
	 * @throws ResourceNotFoundException
	 */
	@PostMapping(value = "/mini-statement", consumes = { MediaType.APPLICATION_JSON_VALUE},produces = { MediaType.APPLICATION_JSON_VALUE})
	public ResponseEntity<?> getMiniStatementByCustomerIdAndAccountNo(@RequestBody java.util.Map<String, String> request)
			throws ResourceNotFoundException {
		String customerId = request.get("customerId");
		String accountNo = request.get("accountNo");
		if (customerId == null || customerId.isBlank() || accountNo == null || accountNo.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId and accountNo are required");
		}

		List<Transaction> miniStatement = transactionRepository
				.getMiniStatementUsingCustomerIdAndAccountNo(customerId, accountNo, PageRequest.of(0, 5));

		return ResponseEntity.ok(miniStatement);
	}

}
