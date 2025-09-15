import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Driver {
  id: number;
  name: string;
  email: string;
  phone: string;
  vehicleType: string;
}

@Component({
  selector: 'app-edit-driver-profile',
  templateUrl: './edit-driver-profile.component.html',
  styleUrls: ['./edit-driver-profile.component.css']
})
export class EditDriverProfileComponent implements OnInit {
  driver!: Driver;
  formData: Driver = {
    id: 0,
    name: '',
    email: '',
    phone: '',
    vehicleType: ''
  };

  constructor(private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Please login first!');
      this.router.navigate(['/driver-login']);
      return;
    }

    this.driver = JSON.parse(driverRaw) as Driver;
    this.formData = { ...this.driver };
  }

  onSubmit(): void {
    if (!this.driver) return;

    const backendUrl = `http://localhost:8080/drivers/${this.driver.id}`;  // full URL for backend

    fetch(backendUrl, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(this.formData),
    })
      .then(res => {
        if (!res.ok) throw new Error('Update failed');
        return res.json();
      })
      .then((updatedDriver: Driver) => {
        localStorage.setItem('driver', JSON.stringify(updatedDriver));
        alert('Profile updated successfully!');
        this.router.navigate(['/driver/driver-profile']);
      })
      .catch(err => {
        alert('Update failed!');
        console.error(err);
      });
  }
}
