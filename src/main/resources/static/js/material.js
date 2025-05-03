document.addEventListener('DOMContentLoaded', function() {
  const currentAccountId = localStorage.getItem('currentAccountId');
  const isLoggedIn = localStorage.getItem('isLoggedIn');
  const permissions = localStorage.getItem('permissions');
  
  if (!isLoggedIn) {
    alert("用户未登录");
    window.location.href = '/';
    return;
  }

  // 根据权限控制界面元素显示
  const createForm = document.getElementById('materialForm');
  const createButton = document.getElementById('createButton');
  
  if (permissions === 'user') {
    createForm.style.display = 'block';
    createButton.style.display = 'block';
  } else if (permissions === 'admin') {
    createForm.style.display = 'none';
    createButton.style.display = 'none';
  } else if (permissions === 'auditor') {
    createForm.style.display = 'none';
    createButton.style.display = 'none';
  }

  // 加载分类下拉框
  loadCategories();
  
  // 初始化表单提交
  document.getElementById('materialForm').addEventListener('submit', function(event) {
    event.preventDefault();
    handleMaterialSubmit();
  });

  // 加载素材列表
  // 监听分类选择变化
  document.getElementById('category').addEventListener('change', function() {
    const categoryId = this.value;
    console.log('分类选择变化，categoryId:', categoryId);
    loadMaterials(currentAccountId, permissions, categoryId);
  });

  // 初始加载所有素材
  loadMaterials(currentAccountId, permissions);
});

function loadCategories() {
  fetch('/api/materials/categories', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json'
    }
  })
  .then(response => response.json())
  .then(categories => {
    const select = document.getElementById('category');
    select.innerHTML = '';
    
    categories.forEach(category => {
      const option = document.createElement('option');
      option.value = category.categoryId;
      option.textContent = category.categoryName;
      select.appendChild(option);
    });
  })
  .catch(error => {
    let permissions = localStorage.getItem('permissions');
    if (permissions === 'user') {
      console.error('Error:', error);
      alert('加载分类失败');
    }
  });
}

function handleMaterialSubmit() {
  const currentAccountId = localStorage.getItem('currentAccountId');
  const materialId = document.getElementById('materialId').value;
  const fileInput = document.getElementById('file');
  
  const formData = new FormData();
  formData.append('title', document.getElementById('title').value);
  formData.append('authorId', currentAccountId);
  formData.append('categoryId', document.getElementById('category').value);
  formData.append('description', document.getElementById('description').value);
  if (fileInput.files[0]) {
    formData.append('file', fileInput.files[0]);
  }

  let url = '/api/materials';
  let method = 'POST';
  
  if (materialId) {
    url += `/${materialId}`;
    method = 'PUT';
  }

  fetch(url, {
    method: method,
    body: formData
  })
  .then(response => {
    if (!response.ok) {
      return response.json().then(errorData => {
        throw new Error(errorData.message || '操作失败');
      });
    }
    return response.json();
  })
  .then(data => {
    alert('操作成功');
    window.location.reload();
  })
    .catch(error => {
        console.error('Error:', error);
        if (error.message.includes('无权')) {
            alert('无权更改');
        } else {
            alert('操作失败');
        }
    });
}

function loadMaterials(currentAccountId, permissions, categoryId) {
  let url = '/api/materials';
  if (permissions === 'user') {
    url += `?authorId=${currentAccountId}`;
  }
  if (categoryId) {
    url += (url.includes('?') ? '&' : '?') + `categoryId=${categoryId}`;
  }
  console.log('请求URL:', url);

  Promise.all([
    fetch(url, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    }),
    fetch('/api/audits', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
  ])
  .then(responses => Promise.all(responses.map(res => res.json())))
  .then(([materials, audits]) => {
    const tableBody = document.getElementById('materialTable').getElementsByTagName('tbody')[0];
    tableBody.innerHTML = '';

    materials.forEach(material => {
      const audit = audits.find(a => a.materialId === material.materialId);
      const status = audit ? audit.status : 'pending';
      
      const row = tableBody.insertRow();
      row.insertCell(0).innerText = material.materialId;
      row.insertCell(1).innerText = material.title;
      row.insertCell(2).innerText = material.categoryId;
      row.insertCell(3).innerText = material.authorId;
      
      // 状态单元格添加样式类
      const statusCell = row.insertCell(4);
      statusCell.innerText = status;
      statusCell.classList.add('status-cell');
      if (status === 'published') {
        statusCell.classList.add('status-published');
      } else if (status === 'pending') {
        statusCell.classList.add('status-pending');
      } else if (status === 'archived') {
        statusCell.classList.add('status-archived');
      }

      const cell = row.insertCell(5);
      
      // 普通用户只能对自己创建的素材显示操作按钮
      if ((permissions === 'user' || permissions === null) && parseInt(material.authorId) === parseInt(currentAccountId)) {
        console.log('显示操作按钮给用户，当前权限:', permissions, '素材作者ID:', material.authorId, '当前用户ID:', currentAccountId);
        const updateButton = document.createElement('button');
        updateButton.innerText = '更新';
        updateButton.onclick = () => updateMaterial(material.materialId);
        cell.appendChild(updateButton);

        const deleteButton = document.createElement('button');
        deleteButton.innerText = '删除';
        deleteButton.onclick = () => deleteMaterial(material.materialId);
        cell.appendChild(deleteButton);
      }
      
      // 管理员仅显示删除按钮
      else if (permissions === 'admin') {
        const deleteButton = document.createElement('button');
        deleteButton.innerText = '删除';
        deleteButton.onclick = () => deleteMaterial(material.materialId);
        cell.appendChild(deleteButton);
      }

      // 审核员显示状态切换按钮（根据当前状态显示不同按钮）
      else if (permissions === 'auditor') {
        if (status === 'pending') {
          const publishButton = document.createElement('button');
          publishButton.innerText = '上架';
          publishButton.onclick = () => toggleMaterialStatus(material.materialId, 'published');
          cell.appendChild(publishButton);

          const archiveButton = document.createElement('button');
          archiveButton.innerText = '下架';
          archiveButton.onclick = () => toggleMaterialStatus(material.materialId, 'archived');
          cell.appendChild(archiveButton);
        } else if (status === 'published') {
          const archiveButton = document.createElement('button');
          archiveButton.innerText = '下架';
          archiveButton.onclick = () => toggleMaterialStatus(material.materialId, 'archived');
          cell.appendChild(archiveButton);
        } else if (status === 'archived') {
          const publishButton = document.createElement('button');
          publishButton.innerText = '上架';
          publishButton.onclick = () => toggleMaterialStatus(material.materialId, 'published');
          cell.appendChild(publishButton);
        }
      }
    });
  })
  .catch(error => {
    console.error('Error:', error);
    alert('加载素材列表失败');
  });
}

function updateMaterial(materialId) {
  fetch(`/api/materials/${materialId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json'
    }
  })
  .then(response => response.json())
  .then(material => {
    document.getElementById('title').value = material.title;
    document.getElementById('category').value = material.categoryId;
    document.getElementById('description').value = material.description;
    document.getElementById('materialId').value = material.materialId;
    document.getElementById('createButton').innerText = '更新素材';
  })
  .catch(error => {
    console.error('Error:', error);
    alert('获取素材信息失败');
  });
}

function deleteMaterial(materialId) {
  if (!confirm('确定要删除这个素材吗？')) {
    return;
  }

  const permissions = localStorage.getItem('permissions');
  const currentUserId = localStorage.getItem('currentAccountId');
  let url = `/api/materials/admin/${materialId}`;
  
  if (permissions === 'user') {
    url = `/api/materials/${materialId}`;
  }

  console.log('删除调试信息:');
  console.log('当前用户ID:', currentUserId);
  console.log('请求URL:', url);
  console.log('权限:', permissions);

  fetch(url, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
      'X-Current-User': currentUserId
    }
  })
  .then(response => {
    console.log('响应状态:', response.status);
    if (!response.ok) {
      return response.json().then(errorData => {
        console.error('删除错误详情:', errorData);
        throw new Error(errorData.message || '删除失败');
      });
    }
    alert('删除成功');
    window.location.reload();
  })
    .catch(error => {
        console.error('删除操作错误:', error);
        alert('操作失败');
    });
}

function toggleMaterialStatus(materialId, status) {
  const currentAccountId = localStorage.getItem('currentAccountId');
  fetch(`/api/materials/auditor/${materialId}/status?status=${status}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'X-Current-User': currentAccountId
    }
  })
  .then(response => {
    if (!response.ok) {
      return response.json().then(errorData => {
        throw new Error(errorData.message || '状态更新失败');
      });
    }
    alert('状态更新成功');
    window.location.reload();
  })
  .catch(error => {
    console.error('Error:', error);
    alert(error.message);
  });
}
