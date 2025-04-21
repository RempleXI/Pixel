document.addEventListener('DOMContentLoaded', function() {
    document.getElementById('loginForm').addEventListener('submit', function(event) {
        event.preventDefault();
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;

        fetch('/api/accounts/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(errorData => {
                    throw new Error(errorData.message);
                });
            }
            return response.json();
        })
        .then(data => {
            alert('登录成功');  // 显示登录成功通知
            console.log('登录成功:', data);
            localStorage.setItem('isLoggedIn', 'true');  // 设置登录状态
            localStorage.setItem('permissions', data.permissions);  // 设置权限信息
            localStorage.setItem('currentAccountId', data.accountId);
            window.location.href = '/';  // 登录成功后跳转到主页
        })
        .catch(error => {
            console.error('Error:', error);
            alert(error.message);  // 显示错误信息给用户
        });
    });
});

window.onload = function() {
    const isLoggedIn = localStorage.getItem('isLoggedIn');

    if (isLoggedIn === 'true') {
        // 用户已经登录，重定向到主页
        window.location.href = '/'; // 或者你可以设置为'/admin'等管理员页面
    }
}
