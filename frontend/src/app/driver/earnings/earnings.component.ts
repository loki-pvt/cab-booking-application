import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

interface Earnings {
  available: number;
}

@Component({
  selector: 'app-driver-earnings',
  templateUrl: './earnings.component.html',
  styleUrls: ['./earnings.component.css']
})
export class EarningsComponent implements OnInit {
  totalEarnings: number = 0;
  driver: any = null;

  constructor(private router: Router) {}

  ngOnInit(): void {
    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Please log in first.');
      this.router.navigate(['/driver-login']);
      return;
    }
    this.driver = JSON.parse(driverRaw);

    // Use full backend URL if Angular proxy is not configured
    const backendUrl = `http://localhost:8080/drivers/balance/${encodeURIComponent(this.driver.email)}`;

    fetch(backendUrl)
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch balance');
        return res.json();
      })
      .then((data: Earnings) => {
        this.totalEarnings = data.available || 0;
      })
      .catch(err => {
        console.error(err);
        alert('Could not load earnings.');
      });
  }

  redirectToWithdraw() {
    this.router.navigate(['/driver/withdraw']);
  }
}
