document.addEventListener('DOMContentLoaded', function() {
    // 从URL获取分类名
    const urlParams = new URLSearchParams(window.location.search);
    const categoryName = urlParams.get('name');
    
    if (!categoryName) {
        window.location.href = '/index.html';
        return;
    }

    // 设置页面标题
    document.getElementById('category-title').textContent = categoryName;
    
    // 加载分类素材
    loadCategoryMaterials(categoryName);
});

// 加载分类素材
async function loadCategoryMaterials(categoryName) {
    try {
        const response = await fetch(`/api/materials?category=${encodeURIComponent(categoryName)}`);
        const materials = await response.json();
        
        const container = document.getElementById('materials-container');
        if (!container) return;
        
        container.innerHTML = '';
        
        materials.forEach(material => {
            const card = document.createElement('div');
            card.className = 'material-card';
            card.innerHTML = `
                <img src="${material.filePath ? '/uploads/' + material.filePath : '/favicon.ico'}" alt="${material.title}" onerror="this.src='/favicon.ico'">
                <h3>${material.title}</h3>
                <p>${material.description}</p>
                <button onclick="viewMaterial(${material.materialId})">查看详情</button>
            `;
            container.appendChild(card);
        });
    } catch (error) {
        console.error('加载分类素材失败:', error);
    }
}

// 查看素材详情
function viewMaterial(materialId) {
    window.location.href = `/material-detail.html?id=${materialId}`;
}
