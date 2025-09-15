// main.js - Common UI behaviors
document.addEventListener("DOMContentLoaded", () => {
    console.log("Main script loaded");

    const currentYear = new Date().getFullYear();
    const footer = document.querySelector(".footer-year");
    if (footer) {
        footer.textContent = currentYear;
    }
});
