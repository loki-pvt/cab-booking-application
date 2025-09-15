import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-rider-dashboard',
  templateUrl: './rider-dashboard.component.html',
  styleUrls: ['./rider-dashboard.component.css'],
})
export class RiderDashboardComponent implements OnInit {
  rider: any = null;
  locationDisplay = 'Click a button below to set location';
  notificationMessage = 'Loading your ride status...';

  private apiBase = 'http://localhost:8080';

  constructor(private router: Router) {}

  /** Public navigation wrapper */
  navigateTo(url: string): void {
    this.router.navigate([url]);
  }

  ngOnInit(): void {
    const riderStr = localStorage.getItem('loggedInRider');
    if (!riderStr) {
      alert('Rider not logged in');
      this.navigateTo('/rider-login');
      return;
    }

    this.rider = JSON.parse(riderStr);
    if (!this.rider.email) {
      alert('Rider not logged in');
      this.navigateTo('/rider-login');
      return;
    }

    const savedLocationStr = localStorage.getItem('riderLocation');
    if (savedLocationStr) {
      const savedLocation = JSON.parse(savedLocationStr);
      if (savedLocation.address) {
        this.locationDisplay = `${savedLocation.address}, ${savedLocation.city}, ${savedLocation.state} - ${savedLocation.pincode}`;
      } else if (savedLocation.city && savedLocation.state && savedLocation.pincode) {
        this.locationDisplay = `${savedLocation.city}, ${savedLocation.state} - ${savedLocation.pincode}`;
      }
    }

    this.loadRideStatus();
  }

  logout(): void {
    localStorage.clear();
    alert('Logged out successfully');
    this.navigateTo('/'); // updated to match home route
  }


  detectLocationAutomatically(): void {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => this.showPosition(pos),
        (err) => this.showError(err),
        { enableHighAccuracy: true }
      );
    } else {
      this.locationDisplay = 'Geolocation not supported by browser.';
    }
  }

  private showPosition(position: GeolocationPosition): void {
    const lat = position.coords.latitude;
    const lng = position.coords.longitude;
    const apiKey = '4cca5ca8d8b6498d9d088c9825365a28';

    const apiURL = `https://api.opencagedata.com/geocode/v1/json?q=${lat}+${lng}&key=${apiKey}`;

    fetch(apiURL)
      .then((res) => res.json())
      .then((data) => {
        if (data.results && data.results.length > 0) {
          const components = data.results[0].components;
          const city = components.city || components.town || components.village || '';
          const state = components.state || '';
          const pincode = components.postcode || '';
          const address = data.results[0].formatted;

          this.locationDisplay = address;

          const locObj = { city, state, pincode };
          localStorage.setItem('riderLocation', JSON.stringify(locObj));

          this.updateRiderLocation(city, state, pincode);
        } else {
          this.locationDisplay = 'Unable to detect address.';
        }
      })
      .catch((err) => {
        console.error(err);
        this.locationDisplay = 'Error fetching location.';
      });
  }

  private updateRiderLocation(city: string, state: string, pincode: string): void {
    fetch(`${this.apiBase}/customers/${this.rider.id}/location`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ city, state, pincode }),
    })
      .then((res) => {
        if (res.ok) {
          console.log('Rider location updated successfully');
        } else {
          console.error('Failed to update rider location');
        }
      })
      .catch((err) => console.error('Error updating rider location:', err));
  }

  private showError(error: GeolocationPositionError): void {
    switch (error.code) {
      case error.PERMISSION_DENIED:
        this.locationDisplay = 'User denied the request for Geolocation.';
        break;
      case error.POSITION_UNAVAILABLE:
        this.locationDisplay = 'Location information is unavailable.';
        break;
      case error.TIMEOUT:
        this.locationDisplay = 'The request to get user location timed out.';
        break;
      default:
        this.locationDisplay = 'An unknown error occurred.';
        break;
    }
  }

  triggerPanic(): void {
  if (confirm('Are you sure you want to send an emergency alert?')) {
    fetch(`${this.apiBase}/customers/${this.rider.id}/panic`, { method: 'POST' })
      .then(async (res) => {
        if (res.ok) {
          alert('Emergency alert sent to your emergency contacts.');
        } else {
          const errorData = await res.json().catch(() => null);
          const errorMessage = errorData?.message || 'Failed to send alert.';
          alert(errorMessage);
        }
      })
      .catch((err) => {
        console.error('Panic alert error:', err);
        alert('Something went wrong while sending the alert.');
      });
  }
}


  loadRideStatus(): void {
    fetch(`${this.apiBase}/ride-requests/customer/${this.rider.id}`)
      .then((res) => res.json())
      .then((data: any[]) => {
        if (Array.isArray(data) && data.length > 0) {
          const latestRide = data.reduce((max, ride) => (ride.id > max.id ? ride : max), data[0]);

          switch (latestRide.status.toUpperCase()) {
            case 'PENDING':
              this.notificationMessage = 'Your ride has been booked. Please wait for the driver to accept it.';
              break;
            case 'ACCEPTED':
              this.notificationMessage = 'Your ride has been accepted by a driver. Get ready!';
              break;
            case 'RIDE_STARTED':
              this.notificationMessage = 'Your ride has started. Enjoy your trip!';
              break;
            case 'RIDE_ENDED':
              this.notificationMessage = 'Your ride has ended. Hope you had a good journey!';
              break;
            case 'CANCELLED':
              this.notificationMessage = 'Your ride was cancelled. Please try booking again.';
              break;
            default:
              this.notificationMessage = 'No recent ride activity found.';
          }
        } else {
          this.notificationMessage = 'No ride requests found.';
        }
      })
      .catch((err) => {
        console.error('Error fetching ride status:', err);
        this.notificationMessage = 'Unable to fetch ride status.';
      });
  }
}
