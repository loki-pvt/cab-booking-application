// admin.js - Admin panel logic
async function loadUsers() {
    try {
        const res = await fetch("/admin/users");
        const users = await res.json();

        const table = document.getElementById("userTable");
        users.forEach(user => {
            const row = table.insertRow();
            row.innerHTML = `<td>${user.id}</td><td>${user.name}</td><td>${user.email}</td><td>${user.role}</td>`;
        });
    } catch (err) {
        console.error("Failed to load users:", err);
    }
}

loadUsers();
