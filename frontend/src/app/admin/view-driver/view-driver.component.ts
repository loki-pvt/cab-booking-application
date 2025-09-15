import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-view-driver',
  templateUrl: './view-driver.component.html',
  styleUrls: ['./view-driver.component.css']
})
export class ViewDriverComponent implements OnInit {
  driverEmail: string | null = null;
  driver: any = null;
  errorMessage: string | null = null;

  private apiBase = 'http://localhost:8080';

  constructor(
    private route: ActivatedRoute,
    private http: HttpClient,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.driverEmail = this.route.snapshot.queryParamMap.get('email');
    if (this.driverEmail) {
      this.loadDriverDetails(this.driverEmail);
    } else {
      this.errorMessage = 'No email provided in URL.';
    }
  }

  loadDriverDetails(email: string): void {
    this.http.get(`${this.apiBase}/drivers/email/${encodeURIComponent(email)}`).subscribe({
      next: (data) => {
        this.driver = data;
        this.errorMessage = null;
      },
      error: () => {
        this.errorMessage = 'Driver not found';
        this.driver = null;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/admin/manage-drivers']);
  }
}
