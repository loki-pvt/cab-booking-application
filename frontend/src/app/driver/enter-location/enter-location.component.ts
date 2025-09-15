import { Component } from '@angular/core';
import { Router } from '@angular/router';

interface LocationData {
  address?: string;
  city: string;
  state: string;
  pincode: string;
}

@Component({
  selector: 'app-enter-location',
  templateUrl: './enter-location.component.html',
  styleUrls: ['./enter-location.component.css']
})
export class EnterLocationComponent {
  locationData: LocationData = {
    address: '',
    city: '',
    state: '',
    pincode: ''
  };

  constructor(private router: Router) {}

  submitManualLocation() {
    const { city, state, pincode, address } = this.locationData;

    // Validate required fields
    if (!city.trim() || !state.trim() || !pincode.trim()) {
      alert('Please fill all required fields.');
      return;
    }

    // Check driver login
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Driver not logged in.');
      this.router.navigate(['/driver-login']);
      return;
    }
    const driver = JSON.parse(driverRaw);

    // Save location locally for immediate access
    localStorage.setItem('driverLocation', JSON.stringify({ address, city, state, pincode }));

    // Update location in backend
    fetch(`http://localhost:8080/drivers/${driver.id}/location`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ city, state, pincode })
    })
    .then(response => {
      if (response.ok) {
        alert('Location updated successfully');
        this.router.navigate(['/driver-dashboard']);
      } else {
        alert('Failed to update location');
      }
    })
    .catch(error => {
      console.error('Error:', error);
      alert('Something went wrong.');
    });
  }
}
