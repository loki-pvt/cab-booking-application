import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-rider-register',
  templateUrl: './rider-register.component.html',
  styleUrls: ['./rider-register.component.css']
})
export class RiderRegisterComponent {
  riderForm: FormGroup;
  loading = false;
  responseMsg = '';
  responseClass = '';
  private apiUrl = 'http://localhost:8080/auth/rider/register';

  constructor(private fb: FormBuilder, private http: HttpClient, private router: Router) {
    this.riderForm = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^[A-Za-z ]{2,}$/)]],
      email: ['', [Validators.required, Validators.email, Validators.pattern('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com$')]],
      phone: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      address: ['', Validators.required],
      emergencyContact1: ['', [Validators.required, Validators.email]],
      emergencyContact2: ['', Validators.email]
    });
  }

  // Getters for template
  get name() { return this.riderForm.get('name'); }
  get email() { return this.riderForm.get('email'); }
  get phone() { return this.riderForm.get('phone'); }
  get password() { return this.riderForm.get('password'); }
  get address() { return this.riderForm.get('address'); }
  get emergencyContact1() { return this.riderForm.get('emergencyContact1'); }
  get emergencyContact2() { return this.riderForm.get('emergencyContact2'); }

  onSubmit(): void {
    if (this.riderForm.invalid) {
      this.riderForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.responseMsg = '';
    this.responseClass = '';

    // REMOVE responseType: 'text' to allow JSON error body
    this.http.post<any>(this.apiUrl, this.riderForm.value).subscribe({
      next: () => {
        this.responseMsg = '✅ Rider registered successfully!';
        this.responseClass = 'alert-success';
        setTimeout(() => {
          localStorage.setItem('loggedInRiderEmail', this.riderForm.value.email);
          this.router.navigate(['/rider-login']);
        }, 1000);
      },
      error: (err) => {
        console.error('Registration error:', err);

        // Show backend message if available
        if (err.error && err.error.message) {
          this.responseMsg = `❌ ${err.error.error || 'Error'}: ${err.error.message}`;
        } else {
          this.responseMsg = `❌ Registration failed: ${err.message || 'Unknown error'}`;
        }

        this.responseClass = 'alert-danger';
        this.loading = false;
      },
      complete: () => this.loading = false
    });
  }
}
