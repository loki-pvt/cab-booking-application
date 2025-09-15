import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-rider-login',
  templateUrl: './rider-login.component.html',
  styleUrls: ['./rider-login.component.css']
})
export class RiderLoginComponent {
  riderLoginForm: FormGroup;
  loading = false;
  message = '';

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {
    this.riderLoginForm = this.fb.group({
      email: ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com$')]],
      password: ['', [Validators.required]]
    });
  }

  get email() { return this.riderLoginForm.get('email'); }
  get password() { return this.riderLoginForm.get('password'); }

  onSubmit() {
    if (this.riderLoginForm.invalid) {
      this.riderLoginForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.message = '';

    this.http.post<any>('http://localhost:8080/auth/login', this.riderLoginForm.value).subscribe({
      next: (user) => {
        this.loading = false;
        if (user.role === 'CUSTOMER') {
          alert('Login successful!');
          localStorage.setItem('loggedInRider', JSON.stringify(user));
          this.router.navigate(['/rider/rider-dashboard']);
        } else {
          this.message = 'Access denied: You are not a rider.';
        }
      },
      error: (err) => {
        this.loading = false;

        // Prefer backend-provided message
        if (err.error && err.error.message) {
          this.message = `${err.error.error || 'Error'}: ${err.error.message}`;
        } else if (err.status === 0) {
          this.message = 'Cannot connect to server. Please check your network.';
        } else {
          this.message = 'An unexpected error occurred. Please try again later.';
        }
      }
    });
  }
}
