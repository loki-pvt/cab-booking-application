import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-withdraw',
  templateUrl: './withdraw.component.html',
  styleUrls: ['./withdraw.component.css'],
})
export class WithdrawComponent {
  upiId = '';
  amount: number | null = null;
  message = '';
  messageClass = '';

  constructor(private router: Router) {
    const driver = localStorage.getItem('driver');
    if (!driver) {
      alert('Please log in as driver first.');
      this.router.navigate(['/driver-login']); // match your route here
    }
  }

  async onSubmit() {
    if (!this.upiId.trim() || !this.amount || this.amount <= 0) {
      this.message = 'Please enter valid details.';
      this.messageClass = 'text-danger';
      return;
    }

    const driverRaw = localStorage.getItem('driver');
    if (!driverRaw) {
      alert('Please log in as driver first.');
      this.router.navigate(['/driver-login']);
      return;
    }
    const driver = JSON.parse(driverRaw);

    const withdrawData = {
      email: driver.email,
      upiId: this.upiId.trim(),
      amount: this.amount,
    };

    try {
      const res = await fetch('http://localhost:8080/drivers/withdraw', {  // use your backend URL
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(withdrawData),
      });

      const result = await res.json();

      if (res.ok) {
        this.message = result.message || 'Withdrawal successful!';
        this.messageClass = 'text-success';

        setTimeout(() => {
          this.router.navigate(['/driver-dashboard']);
        }, 2000);
      } else {
        this.message = result.message || 'Withdrawal failed.';
        this.messageClass = 'text-danger';
      }
    } catch (err) {
      console.error('Error:', err);
      this.message = 'Server error. Please try again.';
      this.messageClass = 'text-danger';
    }
  }
}
