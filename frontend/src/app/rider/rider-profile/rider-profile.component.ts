import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Rider {
  id: number | string;
  name: string;
  email: string;
  phone: string;
  emergencyContact1: string;
  emergencyContact2?: string;
}

@Component({
  selector: 'app-rider-profile',
  templateUrl: './rider-profile.component.html',
  styleUrls: ['./rider-profile.component.css']
})
export class RiderProfileComponent implements OnInit {
  rider: Rider = {
    id: '-',
    name: '-',
    email: '-',
    phone: '-',
    emergencyContact1: '-',
    emergencyContact2: '-'
  };

  constructor(private router: Router) {}

  ngOnInit(): void {
    const storedRider = localStorage.getItem('loggedInRider');
    if (!storedRider) {
      alert('Please login first!');
      this.navigateToLogin();
      return;
    }
    this.rider = JSON.parse(storedRider);
  }

  navigateToLogin(): void {
    this.router.navigate(['/rider/rider-login']);
  }

  goToDashboard(): void {
    this.router.navigate(['/rider/rider-dashboard']);
  }

  goToEditProfile(): void {
    this.router.navigate(['/rider/edit-rider-profile']);
  }
}
