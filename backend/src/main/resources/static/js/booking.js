// booking.js - For rider ride booking form
document.getElementById("bookRideForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();

    const formData = {
        pickupLocation: e.target.pickupLocation.value,
        dropLocation: e.target.dropLocation.value,
        rideType: e.target.rideType.value
    };

    try {
        const res = await fetch("/rides", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(formData)
        });

        if (res.ok) {
            const data = await res.json();
            alert("Ride booked successfully!");
            window.location.href = "/html/rider/ride-history.html";
        } else {
            alert("Booking failed.");
        }
    } catch (err) {
        console.error("Booking error:", err);
    }
});
