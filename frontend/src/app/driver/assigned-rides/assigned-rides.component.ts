import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

interface Ride {
  id: number;
  pickupLocation: string;
  dropLocation: string;
  customerName: string;
  status: string;
}

@Component({
  selector: 'app-assigned-rides',
  templateUrl: './assigned-rides.component.html',
  styleUrls: ['./assigned-rides.component.css']
})
export class AssignedRidesComponent implements OnInit {
  rides: Ride[] = [];
  driverEmail: string | null = null;
  loading = false;

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Driver not logged in!');
      this.router.navigate(['/driver-login']);
      return;
    }

    this.driverEmail = JSON.parse(driverRaw).email;
    this.loadAssignedRides();
  }

  loadAssignedRides() {
    if (!this.driverEmail) return;
    this.loading = true;

    this.http.get<Ride[]>(`${this.apiBase}/ride-requests/assigned/${encodeURIComponent(this.driverEmail)}`).subscribe({
      next: (data) => {
        // Only include rides that are not ended
        this.rides = data.filter(ride => ride.status !== 'RIDE_ENDED');
        this.loading = false;
      },
      error: () => {
        alert('Error loading rides.');
        this.loading = false;
      }
    });
  }
  startRide(ride: Ride) {
    this.http.put(`${this.apiBase}/ride-requests/${ride.id}/start`, {}).subscribe({
      next: () => {
        ride.status = 'RIDE_STARTED';
      },
      error: () => {
        alert('Error starting ride.');
      }
    });
  }

endRide(ride: Ride) {
  this.http.put(`${this.apiBase}/ride-requests/${ride.id}/end`, null, { responseType: 'text' }).subscribe({
    next: (message) => {
      alert(message); 
      this.rides = this.rides.filter(r => r.id !== ride.id);
    },
    error: (err) => {
      console.error(err);
      alert('Error ending ride: ' + (err.error || err.message));
    }
  });
}
  returnToDashboard() {
    this.router.navigate(['/driver-dashboard']);
  }
}
