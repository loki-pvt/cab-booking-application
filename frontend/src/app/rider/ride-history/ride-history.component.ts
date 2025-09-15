import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Ride {
  pickupLocation: string;
  dropLocation: string;
  pickupTime: string;
  rideTime: string;
  driverEmail: string;
  fare: number;
  status: string;
}

@Component({
  selector: 'app-ride-history',
  templateUrl: './ride-history.component.html',
  styleUrls: ['./ride-history.component.css'],
})
export class RideHistoryComponent implements OnInit {
  rides: Ride[] = [];
  loading = true;

  constructor(private router: Router) {}

  ngOnInit(): void {
    const riderStr = localStorage.getItem('loggedInRider');
    if (!riderStr) {
      alert('Rider not logged in');
      this.router.navigate(['/rider-login']);
      return;
    }
    const rider = JSON.parse(riderStr);

    if (!rider.id) {
      alert('Rider not logged in');
      this.router.navigate(['/rider-login']);
      return;
    }

    fetch(`http://localhost:8080/rides/customer/${rider.id}`)
      .then((res) => {
        if (!res.ok) throw new Error(`Server returned ${res.status}`);
        return res.json();
      })
      .then((data: Ride[]) => {
        this.rides = data;
        this.loading = false;
      })
      .catch((error) => {
        console.error('Error fetching rides:', error);
        alert('Failed to load ride history.');
        this.loading = false;
      });
  }
}
