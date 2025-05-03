package com.example.pixel.controller;

import com.example.pixel.dto.request.AccountLoginRequestDTO;
import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.dto.response.AccountLoginResponseDTO;
import com.example.pixel.dto.response.ErrorResponse;
import com.example.pixel.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080")
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AccountRequestDTO requestDTO, HttpSession session) {
        try {
            // 检查是否已经登录
            if (session.getAttribute("user") != null) {
                return ResponseEntity.status(403).body(new ErrorResponse("已登录用户无法访问注册页面"));
            }

            AccountResponseDTO createdAccount = accountService.createAccount(requestDTO);
            return ResponseEntity.ok(createdAccount);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@RequestBody AccountRequestDTO requestDTO) {
        AccountResponseDTO createdAccount = accountService.createAccount(requestDTO);
        return ResponseEntity.ok(createdAccount);
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> updateAccount(@PathVariable int accountId, @RequestBody AccountRequestDTO requestDTO) {
        AccountResponseDTO updatedAccount = accountService.updateAccount(accountId, requestDTO);
        return ResponseEntity.ok(updatedAccount);
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable int accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> getAccountById(@PathVariable int accountId) {
        AccountResponseDTO account = accountService.getAccountById(accountId);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<AccountResponseDTO> getAccountByEmail(@PathVariable String email) {
        AccountResponseDTO account = accountService.getAccountByEmail(email);
        return ResponseEntity.ok(account);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponseDTO>> getAllAccounts() {
        List<AccountResponseDTO> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AccountLoginRequestDTO requestDTO, HttpSession session) {
        try {
            // 检查是否已经登录
            if (session.getAttribute("user") != null) {
                return ResponseEntity.status(403).body(new ErrorResponse("已登录用户无法访问登录页面"));
            }


            AccountLoginResponseDTO responseDTO = accountService.login(requestDTO);
            if (responseDTO == null) {
                return ResponseEntity.status(401).body(new ErrorResponse("登录失败"));
            }
            session.setAttribute("user", responseDTO);
            return ResponseEntity.ok(responseDTO);
        } catch (RuntimeException e){
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }


    //返回登录信息
    @PostMapping("/get-login-info")
    public ResponseEntity<AccountLoginResponseDTO> login(@RequestBody AccountLoginRequestDTO loginRequest) {
        // 验证用户登录
        AccountLoginResponseDTO account = accountService.login(loginRequest);

        if (account == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 返回登录响应，包含authorId
        return new ResponseEntity<>(account, HttpStatus.OK);
    }

    @GetMapping("/logout")
    public ResponseEntity<Void> logoutPage(HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        // 清除session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/")).build();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<AccountResponseDTO>> getAllAccountsForAdmin() {
        List<AccountResponseDTO> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<AccountResponseDTO> createAccountByAdmin(@RequestBody AccountRequestDTO requestDTO, HttpSession session) {
        AccountResponseDTO createdAccount = accountService.createAccount(requestDTO);
        return ResponseEntity.ok(createdAccount);
    }

    @PutMapping("/admin/{accountId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<AccountResponseDTO> updateAccountByAdmin(@PathVariable int accountId, @RequestBody AccountRequestDTO requestDTO) {
        AccountResponseDTO updatedAccount = accountService.updateAccount(accountId, requestDTO);
        return ResponseEntity.ok(updatedAccount);
    }

    @DeleteMapping("/admin/{accountId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteAccountByAdmin(@PathVariable int accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }
}
