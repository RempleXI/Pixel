package com.example.pixel.service;

import com.example.pixel.converter.AccountConverter;
import com.example.pixel.dto.request.AccountLoginRequestDTO;
import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountLoginResponseDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.entity.Account;
import com.example.pixel.entity.Material;
import com.example.pixel.mapper.AccountMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceTest {

    private AccountMapper accountMapper;
    private AccountConverter accountConverter;
    private CommentService commentService;
    private AuditService auditService;
    private MaterialService materialService;
    private PurchaseService purchaseService;
    private AccountService service;

    @BeforeEach
    void setUp() {
        accountMapper = mock(AccountMapper.class);
        accountConverter = mock(AccountConverter.class);
        commentService = mock(CommentService.class);
        auditService = mock(AuditService.class);
        materialService = mock(MaterialService.class);
        purchaseService = mock(PurchaseService.class);
        service = new AccountService(accountMapper, accountConverter, commentService,
                auditService, materialService, purchaseService);
    }

    private AccountRequestDTO request(String email, String password) {
        AccountRequestDTO dto = new AccountRequestDTO();
        dto.setEmail(email);
        dto.setUsername("user");
        dto.setPassword(password);
        dto.setPermissions("user");
        return dto;
    }

    @Test
    void createAccountRejectsDuplicateEmail() {
        when(accountMapper.countByEmail("dup@test.com")).thenReturn(1);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.createAccount(request("dup@test.com", "12345678")));

        assertTrue(ex.getMessage().contains("已被注册"));
    }

    @Test
    void createAccountRejectsShortPassword() {
        when(accountMapper.countByEmail("ok@test.com")).thenReturn(0);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.createAccount(request("ok@test.com", "short")));

        assertTrue(ex.getMessage().contains("至少为8个字符"));
    }

    @Test
    void createAccountRejectsFailedInsert() {
        when(accountMapper.countByEmail("ok@test.com")).thenReturn(0);
        when(accountMapper.insert(any(Account.class))).thenReturn(0);

        assertThrows(RuntimeException.class,
                () -> service.createAccount(request("ok@test.com", "12345678")));
    }

    @Test
    void createAccountRejectsMissingGeneratedId() {
        Account account = new Account();
        when(accountMapper.countByEmail("ok@test.com")).thenReturn(0);
        when(accountMapper.insert(any(Account.class))).thenAnswer(invocation -> {
            Account a = invocation.getArgument(0);
            a.setAccountId(null);
            return 1;
        });

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.createAccount(request("ok@test.com", "12345678")));
        assertTrue(ex.getMessage().contains("生成账户ID失败"));
    }

    @Test
    void createAccountSucceeds() {
        Account account = new Account();
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountMapper.countByEmail("ok@test.com")).thenReturn(0);
        when(accountMapper.insert(any(Account.class))).thenAnswer(invocation -> {
            Account a = invocation.getArgument(0);
            a.setAccountId(7);
            return 1;
        });
        when(accountConverter.convertToResponseDTO(any(Account.class))).thenReturn(response);

        AccountResponseDTO result = service.createAccount(request("ok@test.com", "12345678"));

        assertEquals(response, result);
        verify(accountMapper).insert(any(Account.class));
        verify(accountConverter).convertToResponseDTO(any(Account.class));
    }

    @Test
    void updateAccountRejectsMissingAccount() {
        when(accountMapper.selectById(1)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.updateAccount(1, request("x@test.com", "12345678")));

        assertTrue(ex.getMessage().contains("账户未找到"));
    }

    @Test
    void updateAccountRejectsFailedUpdate() {
        Account existing = new Account();
        existing.setAccountId(1);
        when(accountMapper.selectById(1)).thenReturn(existing);
        when(accountMapper.update(any(Account.class))).thenReturn(0);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.updateAccount(1, request("x@test.com", "12345678")));

        assertTrue(ex.getMessage().contains("更新账户失败"));
    }

    @Test
    void updateAccountSucceeds() {
        Account existing = new Account();
        existing.setAccountId(1);
        existing.setPassword("12345678");
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountMapper.selectById(1)).thenReturn(existing);
        when(accountMapper.update(any(Account.class))).thenReturn(1);
        when(accountConverter.convertToResponseDTO(any(Account.class))).thenReturn(response);

        AccountResponseDTO result = service.updateAccount(1, request("x@test.com", "12345678"));

        assertEquals(response, result);
    }

    @Test
    void deleteAccountWithoutMaterialsSucceeds() {
        when(materialService.getMaterialsByAuthor(9)).thenReturn(Collections.<Material>emptyList());
        when(accountMapper.deleteById(9)).thenReturn(1);

        service.deleteAccount(9);

        verify(commentService).deleteCommentsByAccountId(9L);
        verify(purchaseService).deletePurchasesByAccountId(9L);
        verify(materialService).deleteMaterialsByAuthorId(9);
        verify(auditService).deleteAuditsByAuditorId(9);
    }

    @Test
    void deleteAccountWithMaterialsDeletesDependencies() {
        Material m1 = new Material();
        m1.setMaterialId(11);
        Material m2 = new Material();
        m2.setMaterialId(12);
        when(materialService.getMaterialsByAuthor(9)).thenReturn(Arrays.asList(m1, m2));
        when(accountMapper.deleteById(9)).thenReturn(1);

        service.deleteAccount(9);

        verify(commentService).deleteCommentsByMaterialId(11L);
        verify(commentService).deleteCommentsByMaterialId(12L);
        verify(auditService).deleteAuditByMaterialId(11);
        verify(auditService).deleteAuditByMaterialId(12);
    }

    @Test
    void deleteAccountFailsWhenMapperReturnsZero() {
        when(materialService.getMaterialsByAuthor(9)).thenReturn(Collections.<Material>emptyList());
        when(accountMapper.deleteById(9)).thenReturn(0);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.deleteAccount(9));

        assertTrue(ex.getMessage().contains("删除账户及其关联记录失败"));
    }

    @Test
    void deleteAccountWrapsDependencyException() {
        doThrow(new IllegalStateException("boom"))
                .when(commentService).deleteCommentsByAccountId(9L);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.deleteAccount(9));

        assertTrue(ex.getMessage().contains("删除账户及其关联记录失败"));
    }

    @Test
    void getAccountByIdRejectsMissing() {
        when(accountMapper.selectById(3)).thenReturn(null);

        RuntimeException ex = assertThrows
(RuntimeException.class, () -> service.getAccountById(3));
        assertTrue(ex.getMessage().contains("账户未找到"));
    }

    @Test
    void getAccountByIdSucceeds() {
        Account account = new Account();
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountMapper.selectById(3)).thenReturn(account);
        when(accountConverter.convertToResponseDTO(account)).thenReturn(response);

        assertEquals(response, service.getAccountById(3));
    }

    @Test
    void getAccountByEmailRejectsMissing() {
        when(accountMapper.selectByEmail("missing@test.com")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.getAccountByEmail("missing@test.com"));
        assertTrue(ex.getMessage().contains("账户未找到"));
    }

    @Test
    void getAccountByEmailSucceeds() {
        Account account = new Account();
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountMapper.selectByEmail("a@b.c")).thenReturn(account);
        when(accountConverter.convertToResponseDTO(account)).thenReturn(response);

        assertEquals(response, service.getAccountByEmail("a@b.c"));
    }

    @Test
    void getAllAccountsConvertsAll() {
        Account a = new Account();
        Account b = new Account();
        AccountResponseDTO ra = new AccountResponseDTO();
        AccountResponseDTO rb = new AccountResponseDTO();
        when(accountMapper.selectAll()).thenReturn(Arrays.asList(a, b));
        when(accountConverter.convertToResponseDTO(a)).thenReturn(ra);
        when(accountConverter.convertToResponseDTO(b)).thenReturn(rb);

        List<AccountResponseDTO> result = service.getAllAccounts();

        assertEquals(Arrays.asList(ra, rb), result);
    }

    @Test
    void loginReturnsNullForMissingAccount() {
        AccountLoginRequestDTO request = new AccountLoginRequestDTO();
        request.setEmail("nobody@test.com");
        request.setPassword("12345678");
        when(accountMapper.selectByEmail("nobody@test.com")).thenReturn(null);

        assertNull(service.login(request));
    }

    @Test
    void loginReturnsNullForWrongPassword() {
        Account account = new Account();
        account.setPassword("right");
        AccountLoginRequestDTO request = new AccountLoginRequestDTO();
        request.setEmail("a@b.c");
        request.setPassword("wrong");
        when(accountMapper.selectByEmail("a@b.c")).thenReturn(account);

        assertNull(service.login(request));
    }

    @Test
    void loginSucceeds() {
        Account account = new Account();
        account.setAccountId(1);
        account.setEmail("a@b.c");
        account.setUsername("alice");
        account.setPassword("secret");
        account.setPermissions("admin");
        AccountLoginRequestDTO request = new AccountLoginRequestDTO();
        request.setEmail("a@b.c");
        request.setPassword("secret");
        when(accountMapper.selectByEmail("a@b.c")).thenReturn(account);

        AccountLoginResponseDTO result = service.login(request);

        assertEquals(Integer.valueOf(1), result.getAccountId());
        assertEquals("alice", result.getUsername());
        assertEquals("admin", result.getPermissions());
    }

    @Test
    void isEmailExistsTrueWhenCountPositive() {
        when(accountMapper.countByEmail("x@test.com")).thenReturn(2);
        assertTrue(service.isEmailExists("x@test.com"));
    }

    @Test
    void isEmailExistsFalseWhenCountZero() {
        when(accountMapper.countByEmail("x@test.com")).thenReturn(0);
        assertFalse(service.isEmailExists("x@test.com"));
    }
}
