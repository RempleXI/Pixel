package com.example.pixel.controller;

import com.example.pixel.dto.request.AccountLoginRequestDTO;
import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountLoginResponseDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.dto.response.ErrorResponse;
import com.example.pixel.service.AccountService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountControllerTest {

    private AccountService accountService;
    private AccountController controller;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        controller = new AccountController(accountService);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private AccountRequestDTO request() {
        AccountRequestDTO dto = new AccountRequestDTO();
        dto.setEmail("a@b.c");
        dto.setUsername("alice");
        dto.setPassword("12345678");
        dto.setPermissions("user");
        return dto;
    }

    @Test
    void registerReturnsCreatedWhenSessionEmpty() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(null);
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountService.createAccount(any(AccountRequestDTO.class))).thenReturn(response);

        ResponseEntity<?> result = controller.register(request(), session);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void registerReturnsForbiddenWhenAlreadyLoggedIn() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(new Object());

        ResponseEntity<?> result = controller.register(request(), session);

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals("已登录用户无法访问注册页面",
                ((ErrorResponse) result.getBody()).getMessage());
    }

    @Test
    void registerReturnsBadRequestWhenServiceFails() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(null);
        when(accountService.createAccount(any(AccountRequestDTO.class))).thenThrow(new RuntimeException("bad"));

        ResponseEntity<?> result = controller.register(request(), session);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("bad", ((ErrorResponse) result.getBody()).getMessage());
    }

    @Test
    void createAccountReturnsOk() {
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountService.createAccount(any(AccountRequestDTO.class))).thenReturn(response);

        ResponseEntity<AccountResponseDTO> result = controller.createAccount(request());

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void updateAccountReturnsOk() {
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountService.updateAccount(eq(1), any(AccountRequestDTO.class))).thenReturn(response);

        ResponseEntity<AccountResponseDTO> result = controller.updateAccount(1, request());

        assertEquals(response, result.getBody());
    }

    @Test
    void deleteAccountReturnsNoContent() {
        ResponseEntity<Void> result = controller.deleteAccount(2);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(accountService).deleteAccount(2);
    }

    @Test
    void getAccountByIdReturnsOk() {
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountService.getAccountById(3)).thenReturn(response);

        assertEquals(response, controller.getAccountById(3).getBody());
    }

    @Test
    void getAccountByEmailReturnsOk() {
        AccountResponseDTO response = new AccountResponseDTO();
        when(accountService.getAccountByEmail("a@b.c")).thenReturn(response);

        assertEquals(response, controller.getAccountByEmail("a@b.c").getBody());
    }

    @Test
    void getAllAccountsReturnsOk() {
        List<AccountResponseDTO> list = Arrays.asList(new AccountResponseDTO());
        when(accountService.getAllAccounts()).thenReturn(list);

        assertEquals(list, controller.getAllAccounts().getBody());
    }

    @Test
    void loginReturnsForbiddenWhenSessionHasUser() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(new Object());

        ResponseEntity<?> result = controller.login(new AccountLoginRequestDTO(), session);

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
    }

    @Test
    void loginReturnsUnauthorizedWhenNullResponse() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(null);
        when(accountService.login(any(AccountLoginRequestDTO.class))).thenReturn(null);

        ResponseEntity<?> result = controller.login(new AccountLoginRequestDTO(), session);

        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertEquals("登录失败", ((ErrorResponse) result.getBody()).getMessage());
    }

    @Test
    void loginReturnsOkAndStoresSession() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(null);
        AccountLoginResponseDTO loginResponse = new AccountLoginResponseDTO(1, "a@b.c", "alice", "user");
        when(accountService.login(any(AccountLoginRequestDTO.class))).thenReturn(loginResponse);

        ResponseEntity<?> result = controller.login(new AccountLoginRequestDTO(), session);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(loginResponse, result.getBody());
        verify(session).setAttribute("user", loginResponse);
    }

    @Test
    void loginReturnsBadRequestWhenServiceThrows() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("user")).thenReturn(null);
        when(accountService.login(any(AccountLoginRequestDTO.class))).thenThrow(new RuntimeException("boom"));

        ResponseEntity<?> result = controller.login(new AccountLoginRequestDTO(), session);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("boom", ((ErrorResponse) result.getBody()).getMessage());
    }

    @Test
    void getLoginInfoThrowsWhenNull() {
        when(accountService.login(any(AccountLoginRequestDTO.class))).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> controller.login(new AccountLoginRequestDTO()));
    }

    @Test
    void getLoginInfoReturnsOkWhenFound() {
        AccountLoginResponseDTO response = new AccountLoginResponseDTO(1, "a@b.c", "alice", "user");
        when(accountService.login(any(AccountLoginRequestDTO.class))).thenReturn(response);

        ResponseEntity<AccountLoginResponseDTO> result = controller.login(new AccountLoginRequestDTO());

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void logoutWithoutAuthenticationAndSessionReturnsRedirect() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getSession(false)).thenReturn(null);

        ResponseEntity<Void> result = controller.logoutPage(request, response);

        assertEquals(HttpStatus.FOUND, result.getStatusCode());
    }

    @Test
    void logoutWithAuthenticationAndSessionInvalidates() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);

        ResponseEntity<Void> result = controller.logoutPage(request, response);

        assertEquals(HttpStatus.FOUND, result.getStatusCode());
        verify(session, atLeastOnce()).invalidate();
    }

    @Test
    void adminEndpointsDelegate() {
        List<AccountResponseDTO> list = Arrays.asList(new AccountResponseDTO());
        AccountResponseDTO response = new AccountResponseDTO();
        HttpSession session = mock(HttpSession.class);
        when(accountService.getAllAccounts()).thenReturn(list);
        when(accountService.createAccount(any(AccountRequestDTO.class))).thenReturn(response);
        when(accountService.updateAccount(eq(1), any(AccountRequestDTO.class))).thenReturn(response);

        assertEquals(list, controller.getAllAccountsForAdmin().getBody());
        assertEquals(response, controller.createAccountByAdmin(request(), session).getBody());
        assertEquals(response, controller.updateAccountByAdmin(1, request()).getBody());
        assertEquals(HttpStatus.NO_CONTENT, controller.deleteAccountByAdmin(1).getStatusCode());
    }

    private AccountLoginRequestDTO anyLogin() {
        return new AccountLoginRequestDTO();
    }
}
