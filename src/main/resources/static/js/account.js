document.addEventListener('DOMContentLoaded', function() {
  const isLoggedIn = localStorage.getItem('isLoggedIn');
  const permissions = localStorage.getItem('permissions');
  const currentAccountId = localStorage.getItem('accountId');
  console.log("currentAccountId:",currentAccountId);
  console.log("isLoggedIn:", isLoggedIn);
  console.log("permissions:", permissions);
  if (!isLoggedIn) {
    alert("用户未登录");
    console.log("用户未登录");
    window.location.href = '/';
  } else if (permissions !== 'admin') {
    alert("非管理员用户，无权限访问账户管理页面");
    console.log("非管理员用户，无权限访问账户管理页面");
    window.location.href = '/';
  } else {
    // 用户是管理员，加载数据内容
    document.getElementById('accountForm').addEventListener('submit', function(event) {
      event.preventDefault();
      const email = document.getElementById('email').value;
      const username = document.getElementById('username').value;
      const password = document.getElementById('password').value;
      const permissions = document.getElementById('permissions').value;
      const accountId = document.getElementById('accountId').value;

      const accountDTO = {
        email: email,
        username: username,
        password: password,
        permissions: permissions
      };

      let url = '/api/accounts/admin';
      let method = 'POST';

      if (accountId) {
        url += `/${accountId}`;
        method = 'PUT';
      }

      fetch(url, {
        method: method,
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(accountDTO)
      })
          .then(response => {
            if (!response.ok) {
              return response.json().then(errorData => {
                errorData.message = "用户操作失败";
                throw new Error(errorData.message);
              });
            }
            return response.json();
          })
          .then(data => {
            alert('账户操作成功');
            console.log('账户操作成功:', data);
            window.location.reload();
          })
          .catch(error => {
            console.error('Error:', error);
            alert(error.message);
          });
    });

    fetch("/api/accounts/admin", {
      method: "GET",
      headers: {
        'Authorization': `Bearer ${getCookie("JSESSIONID")}`
      }
    })
        .then(response => response.json())
        .then(data => {
          populateAccountTable(data, currentAccountId); // 传递 currentAccountId 作为参数
        })
        .catch(error => {
          console.error("Error:", error);
          alert(error.message);
        });
  }
});

function populateAccountTable(accounts, currentAccountId) { // 接受 currentAccountId 作为参数
  const tableBody = document.getElementById("accountTable").getElementsByTagName('tbody')[0];
  tableBody.innerHTML = ''; // 清空表格内容
  accounts.forEach(account => {
    const row = tableBody.insertRow();
    row.insertCell(0).innerText = account.accountId;
    row.insertCell(1).innerText = account.email;
    row.insertCell(2).innerText = account.username;
    row.insertCell(3).innerText = account.permissions;
    const cell = row.insertCell(4);
    const updateButton = document.createElement("button");
    updateButton.innerText = "更新";
    updateButton.onclick = function() {
      document.getElementById("email").value = account.email;
      document.getElementById("username").value = account.username;
      document.getElementById("password").value = account.password;
      document.getElementById("permissions").value = account.permissions;
      document.getElementById("accountId").value = account.accountId;
      document.getElementById("createButton").innerText = "更新账户";
      document.getElementById("accountForm").onsubmit = function(event) { // 调整这里以确保正确绑定表单提交事件
        event.preventDefault();
        updateAccount();
      };
    };
    cell.appendChild(updateButton);

    const deleteButton = document.createElement("button");
    deleteButton.innerText = "删除";
    console.log(account.accountId, currentAccountId);
    deleteButton.onclick = function() {
      if (account.accountId === parseInt(currentAccountId, 10)) { // 确保类型匹配
        alert("不能删除当前登录的用户。");
        return; // 如果是当前登录用户，阻止删除操作
      }
      deleteAccount(account.accountId);
    };
    cell.appendChild(deleteButton);
  });
}

function deleteAccount(accountId) {
  if (!accountId) {
    alert("账户ID无效");
    return;
  }

  fetch(`/api/accounts/admin/${accountId}`, {
    method: "DELETE",
    headers: {
      'Content-Type': 'application/json'
    }
  })
      .then(response => {
        if (!response.ok) {
          return response.json().then(errorData => {
            throw new Error(errorData.message);
          });
        }
        alert('账户删除成功');
        console.log('账户删除成功');
        window.location.reload();
      })
      .catch(error => {
        console.error('Error:', error);
        alert(error.message);
      });
}

function updateAccount() {
  const email = document.getElementById("email").value;
  const username = document.getElementById("username").value;
  const password = document.getElementById("password").value;
  const permissions = document.getElementById("permissions").value;
  const accountId = document.getElementById("accountId").value;

  if (!accountId) {
    alert("账户ID无效");
    return;
  }

  const accountDTO = {
    email: email,
    username: username,
    password: password,
    permissions: permissions
  };

  fetch(`/api/accounts/admin/${accountId}`, {
    method: "PUT",
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(accountDTO)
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
        alert('账户更新成功');
        console.log('账户更新成功:', data);
        window.location.reload();
      })
      .catch(error => {
        console.error('Error:', error);
        alert(error.message);
      });
}

function getCookie(name) {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
}