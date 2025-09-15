import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface DriverLocation {
  city?: string;
  state?: string;
  pincode?: string;
  address?: string;
}

@Component({
  selector: 'app-driver-dashboard',
  templateUrl: './driver-dashboard.component.html',
  styleUrls: ['./driver-dashboard.component.css']
})
export class DriverDashboardComponent implements OnInit {
  driver: any = null;
  locationDisplay = 'Click a button below to set location';
  driverLocation: DriverLocation | null = null;
  apiKey = '4cca5ca8d8b6498d9d088c9825365a28'; //,499e518c27e04514a99e58a4fbe4b468

  constructor(private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Driver not logged in');
      this.navigateTo('/driver-login');
      return;
    }

    this.driver = JSON.parse(driverRaw);

    const savedLocationRaw = localStorage.getItem('driverLocation');
    if (savedLocationRaw) {
      this.driverLocation = JSON.parse(savedLocationRaw);
      if (this.driverLocation) {
        this.updateLocationDisplay(this.driverLocation);
      }
    }
  }

  updateLocationDisplay(location: DriverLocation) {
    if (location.address) {
      this.locationDisplay = location.address;
    } else if (location.city && location.state && location.pincode) {
      this.locationDisplay = `${location.city}, ${location.state} - ${location.pincode}`;
    }
  }

  logout() {
    localStorage.clear();
    alert('Logged out successfully');
    this.navigateTo('/');
  }

  navigateTo(path: string): void {
    this.router.navigate([path]);
  }

  detectLocationAutomatically() {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        position => this.showPosition(position),
        error => this.showError(error),
        { enableHighAccuracy: true }
      );
    } else {
      this.locationDisplay = 'Geolocation not supported by browser.';
    }
  }

  showPosition(position: GeolocationPosition) {
    const lat = position.coords.latitude;
    const lng = position.coords.longitude;

    const apiURL = `https://api.opencagedata.com/geocode/v1/json?q=${lat}+${lng}&key=${this.apiKey}`;

    fetch(apiURL)
      .then(res => res.json())
      .then(data => {
        if (data.results && data.results.length > 0) {
          const components = data.results[0].components;
          const city = components.city || components.town || components.village || '';
          const state = components.state || '';
          const pincode = components.postcode || '';
          const address = data.results[0].formatted;

          this.driverLocation = { city, state, pincode, address };
          localStorage.setItem('driverLocation', JSON.stringify(this.driverLocation));

          // ✅ use only the centralized formatter
          this.updateLocationDisplay(this.driverLocation);

          this.updateDriverLocationBackend(city, state, pincode);
        } else {
          this.locationDisplay = 'Unable to detect address.';
        }
      })
      .catch(() => {
        this.locationDisplay = 'Error fetching location.';
      });
  }

  updateDriverLocationBackend(city: string, state: string, pincode: string) {
    fetch(`http://localhost:8080/drivers/${this.driver.id}/location`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ city, state, pincode })
    })
      .then(response => {
        if (response.ok) {
          console.log('Driver location updated successfully');
        } else {
          console.error('Failed to update driver location');
        }
      })
      .catch(error => console.error('Error updating driver location:', error));
  }

  showError(error: GeolocationPositionError) {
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
}
