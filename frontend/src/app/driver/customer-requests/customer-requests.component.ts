import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

interface RideRequest {
  id: number;
  customerName: string;
  customerPhone: string;
  vehicleType: string;
  passengerCount: number;
  pickupLocation: string;
  dropLocation: string;
  totalFare: number;
}

@Component({
  selector: 'app-customer-requests',
  templateUrl: './customer-requests.component.html',
  styleUrls: ['./customer-requests.component.css']
})
export class CustomerRequestsComponent implements OnInit {
  driver: any = null;
  driverLocation: any = null;
  filteredRequests: RideRequest[] = [];
  loading = true;
  acceptDisabled = false;
  errorMessage: string | null = null;

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    const locationRaw = localStorage.getItem('driverLocation');

    if (!driverRaw) {
      alert('Please login first.');
      this.router.navigate(['/driver-login']);
      return;
    }

    if (!locationRaw) {
      alert('Please set your location in the dashboard before viewing customer requests.');
      this.router.navigate(['/driver-dashboard']);
      return;
    }

    this.driver = JSON.parse(driverRaw);
    this.driverLocation = JSON.parse(locationRaw);

    this.loadPendingRequests();
  }

  loadPendingRequests() {
    this.http.get<RideRequest[]>(`${this.apiBase}/ride-requests/pending`).subscribe({
      next: (requests) => {
        this.filteredRequests = requests.filter(req =>
          req.vehicleType.toLowerCase() === this.driver.vehicleType.toLowerCase() &&
          req.pickupLocation.toLowerCase().includes(this.driverLocation.city.toLowerCase())
        );

        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Failed to load ride requests.';
        this.loading = false;
      }
    });
  }

  acceptRide(rideId: number) {
    this.acceptDisabled = true;

    this.http.put<RideRequest>(
      `${this.apiBase}/ride-requests/${rideId}/accept`,
      { driverEmail: this.driver.email },
      { headers: { 'Content-Type': 'application/json' } }
    ).subscribe({
      next: (data) => {
        localStorage.setItem('acceptedRide', JSON.stringify(data));
        this.router.navigate(['/driver/ride-accept-success']);
      },
      error: () => {
        alert('Error accepting ride!');
        this.acceptDisabled = false;
      }
    });
  }

  // Public method for navigation to avoid private usage in template
  goToDriverDashboard(): void {
    this.router.navigate(['/driver-dashboard']);
  }
}
