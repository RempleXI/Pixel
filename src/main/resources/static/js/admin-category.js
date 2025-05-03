document.addEventListener('DOMContentLoaded', function() {
    // 检查权限
    const permissions = localStorage.getItem('permissions');
    if (permissions !== 'admin') {
        alert('无权访问');
        window.location.href = '/index.html';
        return;
    }

    // 加载分类列表
    loadCategories();

    // 表单提交处理
    document.getElementById('categoryForm').addEventListener('submit', function(e) {
        e.preventDefault();
        handleCategorySubmit();
    });

    // 取消按钮
    document.getElementById('cancelBtn').addEventListener('click', function() {
        resetForm();
    });
});

function loadCategories() {
    fetch('/api/categories', {
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        }
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('加载分类列表失败');
        }
        return response.json();
    })
    .then(categories => {
        const tbody = document.getElementById('categoryTable').querySelector('tbody');
        tbody.innerHTML = '';

        categories.forEach(category => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${category.categoryId}</td>
                <td>${category.categoryName}</td>
                <td>${category.tags || ''}</td>
                <td>
                    <button class="edit-btn" data-id="${category.categoryId}">编辑</button>
                    <button class="delete-btn" data-id="${category.categoryId}">删除</button>
                </td>
            `;
            tbody.appendChild(tr);
        });

        // 添加编辑按钮事件
        document.querySelectorAll('.edit-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                editCategory(this.dataset.id);
            });
        });

        // 添加删除按钮事件
        document.querySelectorAll('.delete-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                deleteCategory(this.dataset.id);
            });
        });
    })
    .catch(error => {
        console.error('Error:', error);
        alert(error.message);
    });
}

function handleCategorySubmit() {
    const categoryId = document.getElementById('categoryId').value;
    const categoryName = document.getElementById('categoryName').value;
    const tags = document.getElementById('tags').value;

    const category = {
        categoryName: categoryName,
        tags: tags
    };

    const url = categoryId ? `/api/categories/${categoryId}` : '/api/categories';
    const method = categoryId ? 'PUT' : 'POST';

    fetch(url, {
        method: method,
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        },
        body: JSON.stringify(category)
    })
    .then(response => {
        if (!response.ok) {
            throw new Error(categoryId ? '更新分类失败' : '创建分类失败');
        }
        return response.json();
    })
    .then(() => {
        alert('操作成功');
        resetForm();
        loadCategories();
    })
    .catch(error => {
        console.error('Error:', error);
        alert(error.message);
    });
}

function editCategory(categoryId) {
    fetch(`/api/categories/${categoryId}`, {
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        }
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('获取分类信息失败');
        }
        return response.json();
    })
    .then(category => {
        document.getElementById('categoryId').value = category.categoryId;
        document.getElementById('categoryName').value = category.categoryName;
        document.getElementById('tags').value = category.tags || '';
        document.getElementById('submitBtn').textContent = '更新分类';
        document.getElementById('cancelBtn').style.display = 'inline-block';
    })
    .catch(error => {
        console.error('Error:', error);
        alert(error.message);
    });
}

function deleteCategory(categoryId) {
    if (!confirm('确定要删除这个分类吗？')) {
        return;
    }

    fetch(`/api/categories/${categoryId}`, {
        method: 'DELETE',
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        }
    })
    .then(response => {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error(text || '删除分类失败');
            });
        }
        alert('删除成功');
        loadCategories();
    })
    .catch(error => {
        console.error('Error:', error);
        alert(error.message);
    });
}

function resetForm() {
    document.getElementById('categoryForm').reset();
    document.getElementById('categoryId').value = '';
    document.getElementById('submitBtn').textContent = '提交';
    document.getElementById('cancelBtn').style.display = 'none';
}
