package com.example.pixel.converter;

import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountConverter {

    public AccountResponseDTO convertToResponseDTO(Account account) {
        AccountResponseDTO responseDTO = new AccountResponseDTO();
        responseDTO.setAccountId(account.getAccountId());
        responseDTO.setEmail(account.getEmail());
        responseDTO.setUsername(account.getUsername());
        responseDTO.setPermissions(account.getPermissions());
        return responseDTO;
    }
    public static Account convertFromRequestDTO(AccountRequestDTO requestDTO) {
        Account account = new Account();
        account.setEmail(requestDTO.getEmail());
        account.setUsername(requestDTO.getUsername());
        account.setPassword(requestDTO.getPassword());
        account.setPermissions(requestDTO.getPermissions());
        return account;
    }
}
