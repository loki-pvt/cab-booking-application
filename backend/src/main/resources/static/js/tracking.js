// tracking.js - Track current ride status
async function fetchRideStatus(rideId) {
    try {
        const res = await fetch(`/rides/${rideId}`);
        const ride = await res.json();

        document.getElementById("status").textContent = ride.status;
        document.getElementById("driver").textContent = ride.driver?.name || "Pending";
    } catch (err) {
        console.error("Error fetching ride:", err);
    }
}

// Call with current ride ID
fetchRideStatus(1);
