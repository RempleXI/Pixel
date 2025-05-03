package com.example.pixel.service;

import com.example.pixel.converter.AccountConverter;
import com.example.pixel.dto.request.AccountLoginRequestDTO;
import com.example.pixel.dto.response.AccountLoginResponseDTO;
import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.entity.Account;
import com.example.pixel.entity.Material;
import com.example.pixel.mapper.AccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;
    private final AccountConverter accountConverter;
    private final CommentService commentService;
    private final AuditService auditService;
    private final MaterialService materialService;
    private final PurchaseService purchaseService;

    public AccountResponseDTO createAccount(AccountRequestDTO requestDTO) {
        // 检查邮箱是否重复
        if (isEmailExists(requestDTO.getEmail())) {
            throw new RuntimeException(String.format("电子邮箱已被注册 (email=%s)", requestDTO.getEmail()));
        }

        // 检查密码格式（这里假设密码需要至少8个字符）
        if (requestDTO.getPassword().length() < 8) {
            throw new RuntimeException("密码长度至少为8个字符");
        }

        Account account = AccountConverter.convertFromRequestDTO(requestDTO);
        int result = accountMapper.insert(account);
        if (result <= 0) {
            throw new RuntimeException("插入账户失败");
        }

        // 获取生成的主键值
        Integer generatedId = account.getAccountId();
        if (generatedId == null) {
            throw new RuntimeException("生成账户ID失败");
        }

        // 记录日志或其他操作
        System.out.println("插入账户成功，生成的账户ID为: " + generatedId);

        return accountConverter.convertToResponseDTO(account);
    }

    public AccountResponseDTO updateAccount(int accountId, AccountRequestDTO requestDTO) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new RuntimeException(String.format("账户未找到 (ID=%d)", accountId));
        }

        account = AccountConverter.convertFromRequestDTO(requestDTO);
        account.setAccountId(accountId);

        int result = accountMapper.update(account);
        if (result <= 0) {
            throw new RuntimeException("更新账户失败");
        }

        return accountConverter.convertToResponseDTO(account);
    }

    @Transactional
    public void deleteAccount(int accountId) {
        try {
            // 1. Delete all comments by account (direct comments)
            commentService.deleteCommentsByAccountId((long)accountId);
            
            // 2. Get all materials created by this account
            List<Material> materials = materialService.getMaterialsByAuthor(accountId);
            
            // 3. Delete all comments and audits for each material
            for (Material material : materials) {
                commentService.deleteCommentsByMaterialId(Long.valueOf(material.getMaterialId()));
                auditService.deleteAuditByMaterialId(material.getMaterialId());
            }
            
            // 4. Delete purchases by account
            purchaseService.deletePurchasesByAccountId((long)accountId);
            
            // 5. Delete materials by author (must be after deleting their comments and audits)
            materialService.deleteMaterialsByAuthorId(accountId);
            
            // 6. Delete audits by auditor (direct audits)
            auditService.deleteAuditsByAuditorId(accountId);
            
            // 7. Finally delete account
            int result = accountMapper.deleteById(accountId);
            if (result <= 0) {
                throw new RuntimeException(String.format("删除账户失败 (ID=%d)", accountId));
            }
        } catch (Exception e) {
            throw new RuntimeException("删除账户及其关联记录失败: " + e.getMessage());
        }
    }

    public AccountResponseDTO getAccountById(int accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new RuntimeException(String.format("账户未找到 (ID=%d)", accountId));
        }
        return accountConverter.convertToResponseDTO(account);
    }

    public AccountResponseDTO getAccountByEmail(String email) {
        Account account = accountMapper.selectByEmail(email);
        if (account == null) {
            throw new RuntimeException("账户未找到");
        }
        return accountConverter.convertToResponseDTO(account);
    }

    public List<AccountResponseDTO> getAllAccounts() {
        List<Account> accounts = accountMapper.selectAll();
        return accounts.stream()
                .map(accountConverter::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public AccountLoginResponseDTO login(AccountLoginRequestDTO requestDTO) {
        Account account = accountMapper.selectByEmail(requestDTO.getEmail());
        if (account == null || !account.getPassword().equals(requestDTO.getPassword())) {
            return null;
        }
        return new AccountLoginResponseDTO(account.getAccountId(), account.getEmail(), account.getUsername(), account.getPermissions());
    }

    public boolean isEmailExists(String email) {
        return accountMapper.countByEmail(email) > 0;
    }
}
