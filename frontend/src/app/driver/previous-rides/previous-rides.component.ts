import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Ride {
  customerId: number;
  customerName: string;
  pickupLocation: string;
  dropLocation: string;
  pickupTime: string;
  rideTime?: string | null;
  fare: number;
}

@Component({
  selector: 'app-previous-rides',
  templateUrl: './previous-rides.component.html',
  styleUrls: ['./previous-rides.component.css']
})
export class PreviousRidesComponent implements OnInit {
  rides: Ride[] = [];
  error: string | null = null;

  constructor(private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Driver not logged in');
      this.router.navigate(['/driver-login']);
      return;
    }

    const driver = JSON.parse(driverRaw);
    if (!driver.id) {
      alert('Invalid driver data');
      this.router.navigate(['/driver-login']);
      return;
    }

    fetch(`http://localhost:8080/rides/${driver.id}/previous-rides`)
      .then(res => {
        if (!res.ok) throw new Error(`Failed to fetch ride history: ${res.statusText}`);
        return res.json();
      })
      .then((data: Ride[]) => {
        this.rides = data;
      })
      .catch(err => {
        console.error('Error fetching rides:', err);
        this.error = 'Error loading rides. Please try again later.';
      });
  }
}
