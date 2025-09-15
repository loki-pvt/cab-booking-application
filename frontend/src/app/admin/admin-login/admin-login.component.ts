import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-login',
  templateUrl: './admin-login.component.html',
  styleUrls: ['./admin-login.component.css']
})
export class AdminLoginComponent {
  loginForm: FormGroup;
  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email,  Validators.pattern('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com$')]],
      password: ['', Validators.required]
    });
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.loading = true;

    this.http.post<any>(
      'http://localhost:8080/auth/login',
      this.loginForm.value
    ).subscribe({
      next: (user) => {
        this.loading = false;

        if (user.role?.toUpperCase() === 'ADMIN') {
          this.successMessage = 'Login successful as ADMIN';
          localStorage.setItem('loggedInAdmin', JSON.stringify(user));
          this.router.navigate(['/admin-dashboard']);
        } else {
          this.errorMessage = 'Access denied: You are not an admin.';
        }
      },
      error: (err) => {
        this.loading = false;

        if (err.error && typeof err.error === 'object') {
          // Matches your backend JSON keys
          this.errorMessage = `${err.error.error}: ${err.error.message}`;
        } else if (typeof err.error === 'string') {
          this.errorMessage = err.error;
        } else {
          this.errorMessage = 'An unexpected error occurred.';
        }
      }
    });
  }
}
