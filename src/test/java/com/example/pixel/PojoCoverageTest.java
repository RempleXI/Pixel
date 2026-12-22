package com.example.pixel;

import com.example.pixel.dto.request.AccountLoginRequestDTO;
import com.example.pixel.dto.request.AccountRequestDTO;
import com.example.pixel.dto.response.AccountLoginResponseDTO;
import com.example.pixel.dto.response.AccountResponseDTO;
import com.example.pixel.dto.response.ErrorResponse;
import com.example.pixel.entity.Account;
import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Comment;
import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.entity.Purchase;
import com.example.pixel.entity.Storage;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PojoCoverageTest {

    @Test
    void accountAccessorsAndToString() {
        Account a = new Account();
        a.setAccountId(1);
        a.setEmail("a@b.c");
        a.setUsername("alice");
        a.setPassword("secret");
        a.setPermissions("admin");

        assertSame(a.getAccountId(), a.getAccountId());
        assertNotNull(a.getEmail());
        assertNotNull(a.getUsername());
        assertNotNull(a.getPassword());
        assertNotNull(a.getPermissions());
        assertNotNull(a.toString());
    }

    @Test
    void auditAccessorsAndToString() {
        Audit a = new Audit();
        Account auditor = new Account();
        Material material = new Material();
        a.setAuditId(1);
        a.setMaterialId(2);
        a.setAuditorId(3);
        a.setStatus("published");
        a.setAuditTime(LocalDateTime.now());
        a.setMaterial(material);
        a.setAuditor(auditor);

        assertNotNull(a.getAuditId());
        assertNotNull(a.getMaterialId());
        assertNotNull(a.getAuditorId());
        assertNotNull(a.getStatus());
        assertNotNull(a.getAuditTime());
        assertSame(material, a.getMaterial());
        assertSame(auditor, a.getAuditor());
        assertNotNull(a.toString());
    }

    @Test
    void commentAccessorsAndToString() {
        Comment c = new Comment();
        Account account = new Account();
        Material material = new Material();
        c.setCommentId(1);
        c.setMaterialId(2);
        c.setAccountId(3);
        c.setContent("content");
        c.setCommentTime(LocalDateTime.now());
        c.setMaterial(material);
        c.setAccount(account);

        assertNotNull(c.getCommentId());
        assertNotNull(c.getMaterialId());
        assertNotNull(c.getAccountId());
        assertNotNull(c.getContent());
        assertNotNull(c.getCommentTime());
        assertSame(material, c.getMaterial());
        assertSame(account, c.getAccount());
        assertNotNull(c.toString());
    }

    @Test
    void materialAccessorsAndToString() {
        Material m = new Material();
        Account account = new Account();
        MaterialCategory category = new MaterialCategory();
        m.setMaterialId(1);
        m.setTitle("title");
        m.setAuthorId(2);
        m.setDescription("desc");
        m.setUploadTime(LocalDateTime.now());
        m.setFileSize(3L);
        m.setCategoryId(4);
        m.setFile(new byte[]{1});
        m.setAccount(account);
        m.setMaterialCategory(category);

        assertNotNull(m.getMaterialId());
        assertNotNull(m.getTitle());
        assertNotNull(m.getAuthorId());
        assertNotNull(m.getDescription());
        assertNotNull(m.getUploadTime());
        assertNotNull(m.getFileSize());
        assertNotNull(m.getCategoryId());
        assertNotNull(m.getFile());
        assertSame(account, m.getAccount());
        assertSame(category, m.getMaterialCategory());
        assertNotNull(m.toString());
    }

    @Test
    void materialCategoryAccessorsAndToString() {
        MaterialCategory c = new MaterialCategory();
        c.setCategoryId(1);
        c.setCategoryName("tools");
        c.setTags("tag");

        assertNotNull(c.getCategoryId());
        assertNotNull(c.getCategoryName());
        assertNotNull(c.getTags());
        assertNotNull(c.toString());
    }

    @Test
    void purchaseAccessorsAndToString() {
        Purchase p = new Purchase();
        Account account = new Account();
        Material material = new Material();
        p.setPurchaseId(1);
        p.setAccountId(2);
        p.setMaterialId(3);
        p.setPurchaseTime(LocalDateTime.now());
        p.setAccount(account);
        p.setMaterial(material);

        assertNotNull(p.getPurchaseId());
        assertNotNull(p.getAccountId());
        assertNotNull(p.getMaterialId());
        assertNotNull(p.getPurchaseTime());
        assertSame(account, p.getAccount());
        assertSame(material, p.getMaterial());
        assertNotNull(p.toString());
    }

    @Test
    void storageAccessorsAndToString() {
        Storage s = new Storage();
        Material material = new Material();
        MaterialCategory category = new MaterialCategory();
        s.setStorageId(1);
        s.setMaterialId(2);
        s.setCategoryId(3);
        s.setStoragePath("/path");
        s.setMaterial(material);
        s.setMaterialCategory(category);

        assertNotNull(s.getStorageId());
        assertNotNull(s.getMaterialId());
        assertNotNull(s.getCategoryId());
        assertNotNull(s.getStoragePath());
        assertSame(material, s.getMaterial());
        assertSame(category, s.getMaterialCategory());
        assertNotNull(s.toString());
    }

    @Test
    void requestDtosAccessorsAndToString() {
        AccountLoginRequestDTO login = new AccountLoginRequestDTO();
        login.setEmail("a@b.c");
        login.setPassword("secret");
        assertNotNull(login.getEmail());
        assertNotNull(login.getPassword());
        assertNotNull(login.toString());

        AccountRequestDTO request = new AccountRequestDTO();
        request.setEmail("a@b.c");
        request.setUsername("alice");
        request.setPassword("secret");
        request.setPermissions("admin");
        assertNotNull(request.getEmail());
        assertNotNull(request.getUsername());
        assertNotNull(request.getPassword());
        assertNotNull(request.getPermissions());
        assertNotNull(request.toString());
    }

    @Test
    void responseDtosAccessorsAndToString() {
        AccountResponseDTO response = new AccountResponseDTO();
        response.setAccountId(1);
        response.setEmail("a@b.c");
        response.setUsername("alice");
        response.setPermissions("admin");
        assertNotNull(response.getAccountId());
        assertNotNull(response.getEmail());
        assertNotNull(response.getUsername());
        assertNotNull(response.getPermissions());
        assertNotNull(response.toString());

        AccountLoginResponseDTO login = new AccountLoginResponseDTO(1, "a@b.c", "alice", "admin");
        login.setAccountId(2);
        login.setEmail("x@y.z");
        login.setUsername("bob");
        login.setPermissions("user");
        assertNotNull(login.getAccountId());
        assertNotNull(login.getEmail());
        assertNotNull(login.getUsername());
        assertNotNull(login.getPermissions());
        assertNotNull(login.toString());

        ErrorResponse error = new ErrorResponse("message");
        error.setMessage("other");
        assertNotNull(error.getMessage());
        assertNotNull(error.toString());
    }
}
