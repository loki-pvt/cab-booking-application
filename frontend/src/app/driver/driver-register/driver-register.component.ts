import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-driver-register',
  templateUrl: './driver-register.component.html',
  styleUrls: ['./driver-register.component.css']
})
export class DriverRegisterComponent {
  driverForm: FormGroup;
  files: { [key: string]: File } = {};
  responseMsg: string = '';
  responseClass: string = '';
  readonly MAX_FILE_SIZE_MB = 5;

  constructor(private fb: FormBuilder, private http: HttpClient, private router: Router) {
    this.driverForm = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^[A-Za-z ]{2,}$/)]],
      email: ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com$')]],
      phone: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      vehicleType: ['', [Validators.required, Validators.pattern(/^[A-Za-z ]+$/)]],
      licenseFile: [null, Validators.required],
      vehicleNumberFile: [null, Validators.required],
      idProofFile: [null, Validators.required],
      profilePicture: [null, Validators.required]
    });
  }

  get name() { return this.driverForm.get('name'); }
  get email() { return this.driverForm.get('email'); }
  get phone() { return this.driverForm.get('phone'); }
  get password() { return this.driverForm.get('password'); }
  get vehicleType() { return this.driverForm.get('vehicleType'); }
  get licenseFile() { return this.driverForm.get('licenseFile'); }
  get vehicleNumberFile() { return this.driverForm.get('vehicleNumberFile'); }
  get idProofFile() { return this.driverForm.get('idProofFile'); }
  get profilePicture() { return this.driverForm.get('profilePicture'); }

  onFileSelect(event: Event, field: string) {
    const file = (event.target as HTMLInputElement).files?.[0];

    if (file) {
      const fileSizeMB = file.size / (1024 * 1024);
      if (fileSizeMB > this.MAX_FILE_SIZE_MB) {
        this.responseMsg = `File "${file.name}" exceeds ${this.MAX_FILE_SIZE_MB} MB limit.`;
        this.responseClass = 'alert-danger';
        this.driverForm.get(field)?.setValue(null);
        return;
      }
      this.files[field] = file;
      this.driverForm.get(field)?.setValue(file);
    } else {
      this.driverForm.get(field)?.setValue(null);
    }
  }

  // Submit form
  onSubmit() {
    if (this.driverForm.invalid) {
      this.driverForm.markAllAsTouched();
      return;
    }

    const formData = new FormData();

    // Append non-file fields
    Object.entries(this.driverForm.value).forEach(([key, value]) => {
      if (!(value instanceof File)) {
        formData.append(key, value as string);
      }
    });

    // Append file fields
    Object.entries(this.files).forEach(([key, file]) => {
      formData.append(key, file, file.name);
    });

    this.http.post('http://localhost:8080/driver-requests/upload', formData, { responseType: 'text' })
      .subscribe({
        next: (res) => {
          this.responseMsg = res;
          this.responseClass = 'alert-success';
          setTimeout(() => this.router.navigate(['/driver/request-success']), 150)
        },
        error: (err) => {
          console.error('Upload error:', err);
          if (err.status === 400) {
            this.responseMsg = err.error; // Backend returns file-size error
          } else if (err.status === 409) {
            this.responseMsg = 'A driver with this email already exists.';
          } else {
            this.responseMsg = 'Something went wrong. Please try again later.';
          }
          this.responseClass = 'alert-danger';
        }
      });
  }
}
