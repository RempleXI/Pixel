package com.example.pixel.converter;

import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.entity.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountConverterTest {

    private final AccountConverter converter = new AccountConverter();

    @Test
    void convertToResponseDTOCopiesFields() {
        Account account = new Account();
        account.setAccountId(42);
        account.setEmail("a@b.c");
        account.setUsername("alice");
        account.setPassword("secret");
        account.setPermissions("admin");

        AccountResponseDTO dto = converter.convertToResponseDTO(account);

        assertEquals(Integer.valueOf(42), dto.getAccountId());
        assertEquals("a@b.c", dto.getEmail());
        assertEquals("alice", dto.getUsername());
        assertEquals("admin", dto.getPermissions());
    }

    @Test
    void convertFromRequestDTOCopiesFields() {
        AccountRequestDTO dto = new AccountRequestDTO();
        dto.setEmail("b@c.d");
        dto.setUsername("bob");
        dto.setPassword("12345678");
        dto.setPermissions("user");

        Account account = AccountConverter.convertFromRequestDTO(dto);

        assertEquals("b@c.d", account.getEmail());
        assertEquals("bob", account.getUsername());
        assertEquals("12345678", account.getPassword());
        assertEquals("user", account.getPermissions());
    }
}
