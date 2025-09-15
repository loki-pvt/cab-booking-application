// driver.js - Update ride status
document.querySelectorAll(".update-status-btn")?.forEach(button => {
    button.addEventListener("click", async () => {
        const rideId = button.dataset.rideId;
        const status = button.dataset.status;

        try {
            const res = await fetch(`/rides/${rideId}/status`, {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ status })
            });

            if (res.ok) {
                alert("Ride status updated.");
                location.reload();
            } else {
                alert("Failed to update status.");
            }
        } catch (err) {
            console.error("Status update error:", err);
        }
    });
});
