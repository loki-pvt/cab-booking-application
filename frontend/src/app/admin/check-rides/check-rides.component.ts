import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-check-rides',
  templateUrl: './check-rides.component.html',
  styleUrls: ['./check-rides.component.css']
})
export class CheckRidesComponent implements OnInit {
  rides: any[] = [];
  loading = true;

  private baseUrl = 'http://localhost:8080/rides';

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit(): void {
    this.fetchRides();
  }

  fetchRides(): void {
    this.http.get<any[]>(`${this.baseUrl}/all`).subscribe({
      next: (data) => {
        this.rides = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching rides:', err);
        this.loading = false;
      }
    });
  }

  goToDashboard(): void {
    this.router.navigate(['/admin-dashboard']); // adjust route as per your app
  }
}
