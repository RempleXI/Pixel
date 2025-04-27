// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 检查登录状态
    checkLoginStatus();
    
    // 加载分类按钮
    loadCategories();
    
    // 加载推荐素材
    loadFeaturedMaterials();
});

// 检查登录状态
function checkLoginStatus() {
    // 实现登录状态检查逻辑
    console.log('检查登录状态');
}

// 加载分类按钮
async function loadCategories() {
    try {
        const response = await fetch('/api/categories');
        const categories = await response.json();
        
        const container = document.getElementById('category-buttons');
        if (!container) return;
        
        container.innerHTML = '';
        
        categories.forEach(category => {
            const btn = document.createElement('button');
            btn.className = 'category-btn';
            btn.textContent = category.categoryName;
            btn.onclick = () => {
                window.location.href = `/category.html?name=${encodeURIComponent(category.categoryName)}`;
            };
            container.appendChild(btn);
        });
    } catch (error) {
        console.error('加载分类失败:', error);
    }
}

// 加载推荐素材
async function loadFeaturedMaterials() {
    try {
        console.log('开始加载推荐素材...');
        const response = await fetch('/api/materials?limit=4');
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        const materials = await response.json();
        console.log('获取到的素材数据:', materials);
        
        const container = document.getElementById('materials');
        if (!container) {
            console.error('未找到素材容器元素');
            return;
        }
        
        container.innerHTML = '';
        
        if (!materials || materials.length === 0) {
            container.innerHTML = '<p>暂无推荐素材</p>';
            return;
        }
        
        // 限制最多显示4个精选素材
        materials.slice(0,4).forEach(material => {
            const card = document.createElement('div');
            card.className = 'material-card';
            card.innerHTML = `
                <img src="${material.filePath ? '/uploads/' + material.filePath : '/favicon.ico'}" alt="${material.title || '未命名素材'}" onerror="this.src='/favicon.ico'">
                <h3>${material.title || '未命名素材'}</h3>
                <p>${material.description || '暂无描述'}</p>
                <button onclick="viewMaterial(${material.materialId})">查看详情</button>
            `;
            container.appendChild(card);
        });
    } catch (error) {
        console.error('加载推荐素材失败:', error);
        const container = document.getElementById('materials');
        if (container) {
            container.innerHTML = `<p class="error">加载素材失败: ${error.message}</p>`;
        }
    }
}

// 查看素材详情
function viewMaterial(materialId) {
    window.location.href = `/material-detail.html?id=${materialId}`;
}
