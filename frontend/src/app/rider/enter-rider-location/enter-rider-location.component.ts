import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-enter-rider-location',
  templateUrl: './enter-rider-location.component.html',
  styleUrls: ['./enter-rider-location.component.css']
})
export class EnterRiderLocationComponent implements OnInit {
  rider: { id: number; [key: string]: any } | null = null;
  address = '';
  city = '';
  state = '';
  pincode = '';

  constructor(private router: Router) {}

  ngOnInit() {
    const storedRider = localStorage.getItem('loggedInRider');
    if (!storedRider) {
      alert('Rider not logged in');
      this.navigateTo('/rider-login');
      return;
    }
    this.rider = JSON.parse(storedRider);
  }

  // Public wrapper method for navigation
  public navigateTo(path: string) {
    this.router.navigate([path]);
  }

  async saveLocation() {
    // Validate required fields
    if (!this.city.trim() || !this.state.trim() || !this.pincode.trim()) {
      alert('Please fill in all required fields.');
      return;
    }

    const location = {
      address: this.address.trim(),
      city: this.city.trim(),
      state: this.state.trim(),
      pincode: this.pincode.trim()
    };

    // Save location locally
    localStorage.setItem('riderLocation', JSON.stringify(location));

    if (!this.rider) {
      alert('Rider data missing, please login again.');
      this.navigateTo('/rider-login');
      return;
    }

    try {
      const response = await fetch(`http://localhost:8080/customers/${this.rider.id}/location`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          city: location.city,
          state: location.state,
          pincode: location.pincode
        })
      });

      if (response.ok) {
        alert('Location saved successfully!');
        this.navigateTo('/rider/rider-dashboard');
      } else {
        alert('Failed to update location.');
      }
    } catch (error) {
      console.error('Error updating location:', error);
      alert('Error occurred while updating location.');
    }
  }

  public goToDashboard() {
    this.navigateTo('/rider-dashboard');
  }
}
