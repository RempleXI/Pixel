document.addEventListener('DOMContentLoaded', function() {
    // 从URL获取素材ID
    const urlParams = new URLSearchParams(window.location.search);
    const materialId = urlParams.get('id');
    
    if (!materialId) {
        window.location.href = '/index.html';
        return;
    }

    // 加载素材详情
    loadMaterialDetails(materialId);
    
    // 加载评论
    loadComments(materialId);
    
    // 设置购买按钮事件
    document.getElementById('purchase-btn').addEventListener('click', () => {
        purchaseMaterial(materialId);
    });
    
    // 设置评论提交事件
    document.getElementById('submit-comment').addEventListener('click', () => {
        submitComment(materialId);
    });
});

// 加载素材详情
async function loadMaterialDetails(materialId) {
    try {
        // 并行加载素材详情和审核状态
        const [materialResponse, auditResponse] = await Promise.all([
            fetch(`/api/materials/${materialId}`),
            fetch(`/api/audits/material/${materialId}`)
        ]);
        
        const material = await materialResponse.json();
        const audit = await auditResponse.json();
        
        document.getElementById('material-title').textContent = material.title;
        document.getElementById('material-name').textContent = material.title;
        document.getElementById('material-image').src = material.filePath ? `/uploads/${material.filePath}` : '/favicon.ico';
        document.getElementById('material-image').onerror = function() {
            this.src = '/favicon.ico';
        };
        
        // 显示审核状态（中文标签+颜色）
        const statusElement = document.getElementById('material-audit-status');
        const status = audit?.status || 'unknown';
        
        // 状态映射为中文
        const statusMap = {
            'published': '上架',
            'archived': '下架', 
            'pending': '待审',
            'unknown': '未知'
        };
        
        // 设置文本和颜色类
        statusElement.textContent = statusMap[status];
        statusElement.className = 'audit-status ' + status;
        
        // 加载作者信息
        console.log('正在加载作者信息，作者ID:', material.authorId);
        const authorResponse = await fetch(`/api/accounts/${material.authorId}`);
        if (!authorResponse.ok) {
            throw new Error(`获取作者信息失败: ${authorResponse.status}`);
        }
        const author = await authorResponse.json();
        console.log('获取到的作者信息:', author);
        document.getElementById('material-author').textContent = author.username || author.name || '未知作者';
    } catch (error) {
        console.error('加载素材详情失败:', error);
    }
}

// 购买素材
async function purchaseMaterial(materialId) {
    try {
        // 检查登录状态
        const isLoggedIn = localStorage.getItem('isLoggedIn');
        const accountId = localStorage.getItem('currentAccountId');
        if (isLoggedIn !== 'true' || !accountId) {
            alert('请先登录后再购买素材');
            window.location.href = '/login.html';
            return;
        }

        // 检查素材状态
        const statusElement = document.getElementById('material-audit-status');
        if (statusElement && !statusElement.classList.contains('published')) {
            alert('该素材未上架，无法购买');
            return;
        }

        // 获取审核状态
        const status = statusElement.className.replace('audit-status ', '');

        const response = await fetch(`/api/purchases?status=${encodeURIComponent(status)}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                materialId: materialId,
                accountId: accountId
            })
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '购买失败');
        }
        
        const purchase = await response.json();
        alert(`购买成功!\n订单ID: ${purchase.purchaseId}\n素材: ${document.getElementById('material-name').textContent}\n时间: ${new Date().toLocaleString()}`);
    } catch (error) {
        console.error('购买失败:', error);
        alert('购买失败: ' + error.message);
    }
}

// 加载评论
async function loadComments(materialId) {
    try {
        console.log('正在加载评论，素材ID:', materialId);
        const response = await fetch(`/api/comments/material/${materialId}`);
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || '获取评论失败');
        }
        
        const comments = await response.json();
        if (!Array.isArray(comments)) {
            throw new Error('评论数据格式不正确');
        }
        
        const container = document.getElementById('comments-container');
        container.innerHTML = '';
        

        
        comments.forEach(comment => {
            const commentDiv = document.createElement('div');
            commentDiv.className = 'comment';
            
            // 获取用户名，优先使用username，没有则显示"匿名用户"
            const username = comment.username || comment.account?.username || '匿名用户';
            
            // 格式化时间，处理可能的无效日期
            let commentTime = '未知时间';
            try {
                const date = new Date(comment.commentTime || comment.createdAt);
                if (!isNaN(date.getTime())) {
                    commentTime = date.toLocaleString();
                }
            } catch (e) {
                console.error('日期格式化错误:', e);
            }
            
            commentDiv.innerHTML = `
                <div class="comment-header">
                    <strong>${username}</strong>
                    <span>${commentTime}</span>
                </div>
                <div class="comment-content">
                    ${comment.content}
                    ${(() => {
                        try {
                            const perms = JSON.parse(localStorage.getItem('permissions') || '[]');
                            return (Array.isArray(perms) && perms.includes('admin')) || comment.accountId == localStorage.getItem('currentAccountId');
                        } catch (e) {
                            const permStr = localStorage.getItem('permissions') || '';
                            return permStr.includes('admin') || comment.accountId == localStorage.getItem('currentAccountId');
                        }
                    })() ?
                    `<button class="delete-comment-btn" data-comment-id="${comment.commentId}">删除</button>` : ''}
                </div>
            `;
            
            // 添加删除按钮事件
            const deleteBtn = commentDiv.querySelector('.delete-comment-btn');
            if (deleteBtn) {
                deleteBtn.addEventListener('click', async () => {
                    try {
                        if (confirm('确定要删除这条评论吗？')) {
                            await deleteComment(deleteBtn.dataset.commentId);
                            loadComments(materialId);
                        }
                    } catch (error) {
                        alert(error.message);
                    }
                });
            }
            container.appendChild(commentDiv);
        });
    } catch (error) {
        console.error('加载评论失败:', error);
    }
}

// 检查评论所有者
async function checkCommentOwner(commentId, accountId) {
    try {
        console.log('正在验证评论所有者', {commentId, accountId});
        const response = await fetch(`/api/comments/${commentId}`);
        if (!response.ok) {
            throw new Error('获取评论信息失败');
        }
        const comment = await response.json();
        console.log('获取到的评论信息:', comment);
        console.log('比较结果:', {
            '评论所有者ID': comment.accountId, 
            '当前用户ID': accountId,
            '是否匹配': comment.accountId == accountId
        });
        return comment.accountId == accountId;
    } catch (error) {
        console.error('检查评论所有者失败:', error);
        return false;
    }
}

// 删除评论
async function deleteComment(commentId) {
    try {
        // 获取并验证权限信息
        const currentAccountId = localStorage.getItem('currentAccountId');
        if (!currentAccountId) {
            throw new Error('用户未登录');
        }

        // 处理permissions字段，兼容字符串和数组格式
        let permissions;
        try {
            permissions = JSON.parse(localStorage.getItem('permissions') || '[]');
        } catch (e) {
            // 如果不是JSON格式，转换为数组
            const permStr = localStorage.getItem('permissions') || '';
            permissions = permStr ? [permStr] : [];
        }

        // 验证参数
        if (!commentId || isNaN(commentId)) {
            throw new Error('无效的评论ID');
        }

        // 检查是否是评论所有者或管理员
        const isAdmin = permissions.includes('admin');
        const isOwner = await checkCommentOwner(commentId, currentAccountId);
        
        if (!isAdmin && !isOwner) {
            throw new Error('您没有权限删除此评论');
        }

        const numericAccountId = parseInt(currentAccountId);
        const response = await fetch(`/api/comments/${commentId}?currentAccountId=${numericAccountId}&permissions=${encodeURIComponent(JSON.stringify(permissions))}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + (localStorage.getItem('token') || '')
            }
        });
        
        const result = await response.text();
        if (!response.ok) {
            throw new Error(result || '删除评论失败');
        }
        return result;
    } catch (error) {
        console.error('删除评论失败:', error);
        throw error;
    }
}

// 提交评论
async function submitComment(materialId) {
    // 验证用户登录状态
    const isLoggedIn = localStorage.getItem('isLoggedIn');
    const accountId = localStorage.getItem('currentAccountId');
    if (isLoggedIn !== 'true' || !accountId) {
        alert('请先登录后再发表评论');
        window.location.href = '/login.html';
        return;
    }

    // 获取并验证评论内容
    const content = document.getElementById('comment-input').value.trim();
    if (!content) {
        alert('评论内容不能为空');
        return;
    }
    if (content.length > 500) {
        alert('评论内容不能超过500个字符');
        return;
    }
    if (/[<>"'&]/.test(content)) {
        alert('评论内容包含非法字符');
        return;
    }

    // 验证素材ID
    if (!materialId || isNaN(materialId)) {
        alert('无效的素材ID');
        return;
    }

    try {
        console.log('正在提交评论，素材ID:', materialId, '内容:', content);
        console.log('请求参数:', {
            materialId: parseInt(materialId),
            content: content,
            accountId: parseInt(accountId)
        });
        
        const response = await fetch('/api/comments', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                materialId: parseInt(materialId),
                content: content,
                accountId: parseInt(accountId)
            })
        });
        
        const responseData = await response.json();
        console.log('完整API响应:', {
            status: response.status,
            headers: Object.fromEntries(response.headers.entries()),
            data: responseData
        });
        
        if (!response.ok) {
            console.error('API错误详情:', responseData);
            throw new Error(responseData.error || responseData.message || '发布评论失败');
        }
        
        document.getElementById('comment-input').value = '';
        loadComments(materialId);
        
        // 添加成功提示
        alert('评论发布成功！');
        console.log('评论发布成功:', {
            materialId: materialId,
            accountId: accountId,
            commentId: responseData.id,
            timestamp: new Date().toISOString()
        });
        
        return responseData;
    } catch (error) {
        console.error('提交评论失败:', error);
        alert('提交评论失败: ' + error.message);
    }
}
