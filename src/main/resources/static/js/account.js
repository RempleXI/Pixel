document.addEventListener('DOMContentLoaded', function() {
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
        populateAccountTable(data);
      })
      .catch(error => {
        console.error("Error:", error);
        alert(error.message);
      });
});

function populateAccountTable(accounts) {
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
      document.getElementById("createButton").form.submit = function(event) {
        event.preventDefault();
        updateAccount();
      };
    };
    cell.appendChild(updateButton);

    const deleteButton = document.createElement("button");
    deleteButton.innerText = "删除";
    deleteButton.onclick = function() {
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
window.onload = function() {
  const isLoggedIn = localStorage.getItem('isLoggedIn');
  if (!isLoggedIn) {
    alert("用户未登录");
    console.log("用户未登录");
    // 用户未登录，重定向到主页
    window.location.href = '/';
  }
}