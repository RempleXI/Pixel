package com.example.pixel.service;

import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.entity.Account;
import com.example.pixel.mapper.AccountMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.logging.Logger;
import org.junit.platform.commons.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Sql(scripts = {"/sql/pixel_demo_db.sql"}, executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
@Transactional
@Rollback(false) // 默认情况下，@Transactional 会回滚事务，这里可以省略
public class AccountServiceIntegrationTests {

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private AccountService accountService;

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceIntegrationTests.class);

    @Test
    public void testCreateAccount() {
        AccountRequestDTO requestDTO = new AccountRequestDTO();
        requestDTO.setEmail("newtest0@example.com");
        requestDTO.setUsername("newuser");
        requestDTO.setPassword("newpass");
        requestDTO.setPermissions("user");

        AccountResponseDTO createdAccount = accountService.createAccount(requestDTO);

        logger.info(() -> "Created Account: " + createdAccount.toString());
    }

    @Test
    public void testGetAccountById() {
        int accountId = 14;
        AccountResponseDTO accountResponseDTO = accountService.getAccountById(accountId);

        logger.info(() -> String.format("Retrieved Account by ID: %d, Account: %s", accountId, accountResponseDTO));
    }

    @Test
    public void testGetAccountByEmail() {
        String email = "newtest1@example.com";

        AccountResponseDTO accountResponseDTO = accountService.getAccountByEmail(email);

        logger.info(() -> String.format("Retrieved Account by Email: %s, Account: %s", email, accountResponseDTO));
    }

    @Test
    public void testDeleteAccountById() {
        int accountId = 9;
        accountService.deleteAccount(accountId);

        assertNull(accountMapper.selectById(accountId), "Account should be deleted by ID");
        logger.info(() -> "Deleted Account by ID: " + accountId);
    }

    @Test
    public void testGetAllAccounts() {
        List<AccountResponseDTO> accounts = accountService.getAllAccounts();

        logger.info(() -> "Retrieved All Accounts: " + accounts);
    }

    @Test
    public void testUpdateAccountById() {
        int accountId = 14;

        AccountRequestDTO requestDTO = new AccountRequestDTO();
        requestDTO.setEmail("updatedtest@example.com");
        requestDTO.setUsername("updatedUser");
        requestDTO.setPassword("updatedPass");
        requestDTO.setPermissions("admin");

        AccountResponseDTO accountResponseDTO = accountService.updateAccount(accountId,requestDTO);

        logger.info(() -> String.format("Updated Account by ID: %d, Account: %s", accountId, accountResponseDTO));
    }
}
