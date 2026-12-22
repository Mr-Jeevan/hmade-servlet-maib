package com.servlet.maib.models;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class UserModel {

	private Integer id;
	private String accountNumber;
	private String fullName;
	private String username;
	private String email;
	private String password;
	private Role role;
	private BigDecimal balance;
	private Timestamp createdAt;

	public UserModel() {
		this.balance = BigDecimal.ZERO;
	}

	public UserModel(String fullname, String username, String email, String password, Role role) {
		this.fullName = fullname;
		this.username = username;
		this.email = email;
		this.password = password;
		this.role = role;
		this.balance = BigDecimal.ZERO;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

}