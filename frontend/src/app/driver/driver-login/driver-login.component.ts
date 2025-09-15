import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-driver-login',
  templateUrl: './driver-login.component.html',
  styleUrls: ['./driver-login.component.css']
})
export class DriverLoginComponent {
  email = '';
  password = '';
  loading = false;
  errorMessage = '';

  constructor(private http: HttpClient, private router: Router) {}

  onSubmit(form: any) {
    if (form.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.http.post<any>('http://localhost:8080/auth/login', { email: this.email, password: this.password })
      .subscribe({
        next: (user) => {
          this.loading = false;
          if (user.role === 'DRIVER') {
            localStorage.setItem('driver', JSON.stringify(user));
            localStorage.setItem('driverId', user.id.toString());
            this.router.navigate(['/driver-dashboard']);
          } else {
            this.errorMessage = 'Access denied: You are not a driver.';
          }
        },
        error: (err) => {
          this.loading = false;
          if (err.error && err.error.message) {
            // Use backend's exact error message
            this.errorMessage = `${err.error.error}: ${err.error.message}`;
          } else {
            this.errorMessage = 'An unexpected error occurred. Please try again later.';
          }
        }
      });
  }
}
