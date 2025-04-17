window.onload = function () {
  const isLoggedIn = localStorage.getItem("isLoggedIn");

  if (isLoggedIn === "true") {
    // 隐藏登录和注册按钮，显示管理和登出按钮
    document.getElementById("loginButton").style.display = "none";
    document.getElementById("registerButton").style.display = "none";
    document.getElementById("logoutButton").style.display = "inline";
    document.getElementById("adminButton").style.display = "inline";
  } else {
    // 默认显示登录和注册按钮，隐藏管理和登出按钮
    document.getElementById("loginButton").style.display = "inline";
    document.getElementById("registerButton").style.display = "inline";
    document.getElementById("logoutButton").style.display = "none";
    document.getElementById("adminButton").style.display = "none";
  }

  // 实现登出功能
  document.getElementById("logoutButton").onclick = function () {
    fetch("/logout", {
      // 调用后端的登出接口
      method: "GET",
    })
      .then((response) => {
        if (response.ok) {
          localStorage.removeItem("isLoggedIn"); // 清除登录状态
          window.location.href = "/"; // 重新定向到主页
        } else {
          console.error("登出失败");
        }
      })
      .catch((error) => {
        console.error("Error:", error);
      });
  };
};
