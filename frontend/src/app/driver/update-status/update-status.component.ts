import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Driver {
  id: number;
  status?: string;
  // add other properties if needed
}

@Component({
  selector: 'app-update-status',
  templateUrl: './update-status.component.html',
  styleUrls: ['./update-status.component.css']
})
export class UpdateStatusComponent implements OnInit {
  driver: Driver | null = null;
  status: string = 'AVAILABLE';

  constructor(private router: Router) {}

  ngOnInit(): void {
    const driverData = localStorage.getItem('driver');
    if (!driverData) {
      alert('Please login first!');
      this.router.navigate(['/driver-login']);
      return;
    }
    this.driver = JSON.parse(driverData);
    this.status = this.driver?.status ?? 'AVAILABLE';
  }

  onSubmit() {
    if (!this.driver) return;

    fetch(`http://localhost:8080/drivers/${this.driver.id}/status`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status: this.status })
    })
      .then(res => {
        if (!res.ok) throw new Error('Update failed');
        return res.json();
      })
      .then(updatedDriver => {
        localStorage.setItem('driver', JSON.stringify(updatedDriver));
        alert(`Status updated successfully to ${updatedDriver.status}`);
        this.router.navigate(['/driver-dashboard']);
      })
      .catch(err => {
        alert('Status update failed!');
        console.error(err);
      });
  }
}
