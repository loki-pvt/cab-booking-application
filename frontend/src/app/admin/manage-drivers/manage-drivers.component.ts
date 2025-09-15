import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

interface Driver {
  id: number;
  name: string;
  email: string;
  phone: string;
  vehicleType: string;
}

@Component({
  selector: 'app-manage-drivers',
  templateUrl: './manage-drivers.component.html',
  styleUrls: ['./manage-drivers.component.css']
})
export class ManageDriversComponent implements OnInit {

  drivers: Driver[] = [];
  filteredDrivers: Driver[] = [];
  loading = false;
  errorMsg = '';
  searchEmail = '';

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit() {
    this.loadDrivers();
  }

  loadDrivers() {
    this.loading = true;
    this.errorMsg = '';
    this.http.get<Driver[]>(`${this.apiBase}/drivers`).subscribe({
      next: (data) => {
        this.drivers = data;
        this.filteredDrivers = [...data]; // Copy for filtering
        this.loading = false;
      },
      error: () => {
        this.errorMsg = 'Failed to load drivers.';
        this.loading = false;
      }
    });
  }

  filterDrivers() {
    const search = this.searchEmail.trim().toLowerCase();
    if (search) {
      this.filteredDrivers = this.drivers.filter(driver =>
        driver.email.toLowerCase().includes(search)
      );
    } else {
      this.filteredDrivers = [...this.drivers];
    }
  }

  viewDriver(email: string) {
    this.router.navigate(['/admin/view-driver'], { queryParams: { email } });
  }

  deleteDriver(id: number) {
    if (confirm('Are you sure you want to delete this driver?')) {
      this.http.delete(`${this.apiBase}/drivers/${id}`).subscribe({
        next: () => {
          alert('Driver deleted.');
          this.loadDrivers();
        },
        error: () => {
          alert('Failed to delete driver.');
        }
      });
    }
  }
}
