window.onload = function () {
  // 初始隐藏所有按钮
  document.getElementById("loginButton").style.display = "none";
  document.getElementById("registerButton").style.display = "none";
  document.getElementById("logoutButton").style.display = "none";
  document.getElementById("accountButton").style.display = "none";
  document.getElementById("materialButton").style.display = "none";

  const isLoggedIn = localStorage.getItem("isLoggedIn");
  const permissions = localStorage.getItem("permissions");

  if (isLoggedIn === "true") {
    // 显示管理和登出按钮
    document.getElementById("logoutButton").style.display = "inline";
    document.getElementById("materialButton").style.display = "inline";
    
    // 添加按钮点击事件
    document.getElementById("materialButton").onclick = () => {
      window.location.href = "/material.html";
    };
    document.getElementById("accountButton").onclick = () => {
      window.location.href = "/account.html";
    };
    if (permissions === "admin"){
      document.getElementById("accountButton").style.display = "inline";
      // 添加分类管理入口
      const categoryAdminBtn = document.createElement('button');
      categoryAdminBtn.id = 'categoryAdminBtn';
      categoryAdminBtn.textContent = '分类管理';
      categoryAdminBtn.className = 'nav-btn';
      categoryAdminBtn.onclick = () => {
        window.location.href = 'admin-category.html';
      };
      document.getElementById("navButtons").appendChild(categoryAdminBtn);
    }
  } else {
    // 默认显示登录和注册按钮，隐藏管理和登出按钮
    document.getElementById("loginButton").style.display = "inline";
    document.getElementById("registerButton").style.display = "inline";
    document.getElementById("logoutButton").style.display = "none";
    document.getElementById("accountButton").style.display = "none";
    document.getElementById("materialButton").style.display = "none";
    
    // 添加登录/注册按钮点击事件
    document.getElementById("loginButton").onclick = () => {
      window.location.href = "/login.html";
    };
    document.getElementById("registerButton").onclick = () => {
      window.location.href = "/register.html";
    };
    const categoryAdminBtn = document.getElementById('categoryAdminBtn');
    if (categoryAdminBtn) {
      categoryAdminBtn.remove();
    }
  }

  // 实现登出功能
  document.getElementById("logoutButton").onclick = function () {
    fetch("/logout", {
      method: "GET",
      redirect: 'manual' // 防止自动重定向
    })
    .then(() => {
      // 清除所有本地存储的登录信息
      localStorage.removeItem("isLoggedIn");
      localStorage.removeItem("token");
      localStorage.removeItem("permissions");
      localStorage.removeItem("currentAccountId");
      
      // 强制刷新页面以确保状态清除
      window.location.href = "/";
    })
    .catch((error) => {
      console.error("登出错误:", error);
      window.location.href = "/"; // 出错时也重定向到首页
    });
  };
};
