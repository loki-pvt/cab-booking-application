import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface DriverRequest {
  id: number;
  name: string;
  email: string;
  phone: string;
  vehicleType: string;
  profilePicturePath?: string;
  licenseFilePath?: string;
  vehicleNumberFilePath?: string;
  idProofFilePath?: string;
}

@Component({
  selector: 'app-driver-requests',
  templateUrl: './driver-requests.component.html',
  styleUrls: ['./driver-requests.component.css']
})
export class DriverRequestsComponent implements OnInit {

  requests: DriverRequest[] = [];
  loading = false;
  errorMsg = '';

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.fetchPendingRequests();
  }

  fetchPendingRequests() {
    this.loading = true;
    this.errorMsg = '';
    this.http.get<DriverRequest[]>(`${this.apiBase}/driver-requests/pending`).subscribe({
      next: (data) => {
        this.requests = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Fetch error:', err);
        this.errorMsg = 'Failed to load driver requests.';
        this.loading = false;
      }
    });
  }

  approve(id: number) {
  this.http.put(`${this.apiBase}/driver-requests/approve/${id}`, {}, { responseType: 'text' }).subscribe({
    next: (res) => {
      alert(res); // show backend message
      this.fetchPendingRequests();
    },
    error: (err) => alert('Failed to approve request')
  });
}

reject(id: number) {
  this.http.put(`${this.apiBase}/driver-requests/reject/${id}`, {}, { responseType: 'text' }).subscribe({
    next: (res) => {
      alert(res); // show backend message
      this.fetchPendingRequests();
    },
    error: (err) => alert('Failed to reject request')
  });
}


  getFileUrl(filePath: string | undefined): string {
    return filePath ? `${this.apiBase}/uploads/${filePath}` : '';
  }
}
