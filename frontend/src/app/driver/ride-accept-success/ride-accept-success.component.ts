import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Ride {
  customerName: string;
  customerPhone: string;
  pickupLocation: string;
  dropLocation: string;
  totalFare: number;
}

@Component({
  selector: 'app-ride-accept-success',
  templateUrl: './ride-accept-success.component.html',
  styleUrls: ['./ride-accept-success.component.css']
})
export class RideAcceptSuccessComponent implements OnInit {
  ride: Ride | null = null;

  constructor(private router: Router) {}

  ngOnInit() {
    const rideData = localStorage.getItem('acceptedRide');
    if (!rideData) {
      alert('No accepted ride found!');
      this.router.navigate(['/driver/dashboard']);
    } else {
      this.ride = JSON.parse(rideData);
    }
  }
}
