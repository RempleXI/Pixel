package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.mapper.AuditMapper;
import lombok.RequiredArgsConstructor;

import javax.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditMapper auditMapper;

    @Override
    public Audit getAuditByMaterialId(Integer materialId) {
        return auditMapper.selectByMaterialId(materialId);
    }

    @Override
    public Audit updateAuditStatus(Integer auditId, String status) {
        // 验证状态值
        if (!Collections.unmodifiableList(Arrays.asList("pending", "published", "archived")).contains(status)) {
            throw new IllegalArgumentException("无效的审核状态");
        }

        // 获取当前审核员ID
        Integer auditorId = getCurrentAuditorId();
        
        // 更新审核记录
        Audit audit = auditMapper.selectById(auditId);
        if (audit == null) {
            throw new IllegalArgumentException("审核记录不存在");
        }

        audit.setStatus(status);
        audit.setAuditorId(auditorId);
        audit.setAuditTime(LocalDateTime.now());
        
        auditMapper.update(audit);
        return audit;
    }

    @Override
    public List<Audit> getAllAudits() {
        return auditMapper.selectAll();
    }

    @Override
    public Audit updateAuditStatusByMaterialId(Integer materialId, String status) {
        // 验证状态值
        if (!Collections.unmodifiableList(Arrays.asList("pending", "published", "archived")).contains(status)) {
            throw new IllegalArgumentException("无效的审核状态");
        }

        // 获取或创建审核记录
        Audit audit = auditMapper.selectByMaterialId(materialId);
        if (audit == null) {
            audit = new Audit();
            audit.setMaterialId(materialId);
            audit.setStatus("pending");
            auditMapper.insert(audit);
            audit = auditMapper.selectByMaterialId(materialId);
        }

        // 更新审核状态
        audit.setStatus(status);
        
        // 只有状态不是pending时才设置审核员和时间
        if (!"pending".equals(status)) {
            try {
                Integer auditorId = getCurrentAuditorId();
                audit.setAuditorId(auditorId);
                audit.setAuditTime(LocalDateTime.now());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无效的用户ID");
            }
        }
        
        auditMapper.update(audit);
        return audit;
    }

    private Integer getCurrentAuditorId() {
        // 从请求头中获取当前用户ID
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String userId = request.getHeader("X-Current-User");
        if (userId == null) {
            throw new IllegalArgumentException("无效的用户ID");
        }
        return Integer.parseInt(userId);
    }

    @Override
    public void deleteAuditByMaterialId(Integer materialId) {
        auditMapper.deleteByMaterialId(materialId);
    }

    @Override
    public void deleteAuditsByAuditorId(Integer auditorId) {
        auditMapper.deleteByAuditorId(auditorId);
    }
}
