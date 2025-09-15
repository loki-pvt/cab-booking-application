import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-view-customer',
  templateUrl: './view-customer.component.html',
  styleUrls: ['./view-customer.component.css']
})
export class ViewCustomerComponent implements OnInit {
  customerEmail: string | null = null;
  customer: any = null;
  errorMessage: string | null = null;

  private apiBase = 'http://localhost:8080';

  constructor(private route: ActivatedRoute, private http: HttpClient) {}

  ngOnInit(): void {
    this.customerEmail = this.route.snapshot.queryParamMap.get('email');
    if (this.customerEmail) {
      this.loadCustomerDetails(this.customerEmail);
    } else {
      this.errorMessage = 'No email provided in URL.';
    }
  }

  loadCustomerDetails(email: string): void {
    this.http.get(`${this.apiBase}/customers/email/${encodeURIComponent(email)}`).subscribe({
      next: (data) => {
        this.customer = data;
        this.errorMessage = null;
      },
      error: (err) => {
        if (err.error && err.error.message) {
          // Show backend exception message
          this.errorMessage = `${err.error.error || 'Error'}: ${err.error.message}`;
        } else if (err.status === 0) {
          this.errorMessage = 'Cannot connect to server. Please check your network.';
        } else {
          this.errorMessage = 'An unexpected error occurred.';
        }
        this.customer = null;
      }
    });
  }
}
