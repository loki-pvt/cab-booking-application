import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

interface DriverProfile {
  id: number;
  name: string;
  email: string;
  phone: string;
  vehicleType: string;
  city?: string;
  state?: string;
  pincode?: string;
  profilePicture?: string;
  licenseFilePath?: string;
  vehicleNumberFilePath?: string;
  idProofFilePath?: string;
}

@Component({
  selector: 'app-driver-profile',
  templateUrl: './driver-profile.component.html',
  styleUrls: ['./driver-profile.component.css']
})
export class DriverProfileComponent implements OnInit {
  driver: any = null;
  profile: DriverProfile | null = null;
  photoUrl: string | null = null;
  licenseUrl: string | null = null;
  vehicleUrl: string | null = null;
  idProofUrl: string | null = null;

  private baseUrl = 'http://localhost:8080'; // your backend base URL

  constructor(private router: Router, private http: HttpClient) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Please login first.');
      this.router.navigate(['/driver-login']);
      return;
    }

    this.driver = JSON.parse(driverRaw);

    this.http.get<DriverProfile>(`${this.baseUrl}/drivers/${this.driver.id}`).subscribe({
      next: (data) => {
        this.profile = data;

        this.photoUrl = data.profilePicture ? `${this.baseUrl}/uploads/${data.profilePicture}` : null;
        this.licenseUrl = data.licenseFilePath ? `${this.baseUrl}/uploads/${data.licenseFilePath}` : null;
        this.vehicleUrl = data.vehicleNumberFilePath ? `${this.baseUrl}/uploads/${data.vehicleNumberFilePath}` : null;
        this.idProofUrl = data.idProofFilePath ? `${this.baseUrl}/uploads/${data.idProofFilePath}` : null;
      },
      error: (err) => {
        console.error('Error fetching profile:', err);
        alert('Failed to load profile data.');
      }
    });
  }
}
