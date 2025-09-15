// auth.js - Login/signup related logic
document.getElementById("loginForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();

    const email = e.target.email.value;
    const password = e.target.password.value;

    try {
        const res = await fetch("/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ email, password })
        });

        if (res.ok) {
            const data = await res.json();
            alert("Login successful!");
            window.location.href = "/html/rider/rider-dashboard.html"; // or driver/admin based on role
        } else {
            alert("Login failed. Please check credentials.");
        }
    } catch (err) {
        console.error("Login error:", err);
    }
});
