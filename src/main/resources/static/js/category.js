document.addEventListener('DOMContentLoaded', function() {
    // 从URL获取参数
    const urlParams = new URLSearchParams(window.location.search);
    let categoryId = urlParams.get('categoryId');
    const categoryName = urlParams.get('name');

    // 如果没有categoryId但有name，则根据name查询categoryId
    if (!categoryId && categoryName) {
        fetch('/api/materials/categories')
            .then(response => response.json())
            .then(categories => {
                const category = categories.find(c => c.categoryName === categoryName);
                if (category) {
                    categoryId = category.categoryId;
                    loadCategoryWithId(categoryId);
                } else {
                    window.location.href = '/index.html';
                }
            })
            .catch(() => window.location.href = '/index.html');
    } else if (categoryId) {
        loadCategoryWithId(categoryId);
    } else {
        window.location.href = '/index.html';
    }
});

function loadCategoryWithId(categoryId) {
    // 获取分类名称用于显示
    fetch(`/api/categories/${categoryId}`)
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(category => {
            // 仅在获取到分类名称时才更新标题
            if (category && category.categoryName) {
                document.getElementById('category-title').textContent = category.categoryName;
            }
            // 加载分类素材
            loadCategoryMaterials(categoryId);
        })
        .catch(error => {
            console.error('获取分类信息失败:', error);
            // 保持默认标题不变
            loadCategoryMaterials(categoryId);
        });
}

// 加载分类素材
async function loadCategoryMaterials(categoryId) {
    try {
        const response = await fetch(`/api/materials?categoryId=${categoryId}`);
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
