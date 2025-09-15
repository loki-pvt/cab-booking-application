import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-payment',
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css'],
})
export class PaymentComponent {
  paymentMethod = '';
  cardNumber = '';
  cvv = '';
  expiryDate = '';
  upiId = '';
  bankName = '';
  accountNumber = '';

  constructor(private router: Router) {}

  onPaymentMethodChange(method: string) {
    this.paymentMethod = method;
    // Clear all inputs when payment method changes
    this.cardNumber = '';
    this.cvv = '';
    this.expiryDate = '';
    this.upiId = '';
    this.bankName = '';
    this.accountNumber = '';
  }

  async submitPayment() {
    const ride = JSON.parse(localStorage.getItem('rideToPay') || 'null');
    if (!ride) {
      alert('❌ Ride details not found.');
      return;
    }

    if (!this.paymentMethod) {
      alert('Please select a payment method.');
      return;
    }

    // Prepare payment details
    const paymentDetails: any = { paymentMethod: this.paymentMethod };

    if (this.paymentMethod === 'debit' || this.paymentMethod === 'credit') {
      if (!this.cardNumber.trim() || !this.cvv.trim() || !this.expiryDate.trim()) {
        alert('Please fill all card details.');
        return;
      }
      paymentDetails.cardNumber = this.cardNumber.trim();
      paymentDetails.cvv = this.cvv.trim();
      paymentDetails.expiryDate = this.expiryDate.trim();
    } else if (this.paymentMethod === 'upi') {
      if (!this.upiId.trim()) {
        alert('Please enter your UPI ID.');
        return;
      }
      paymentDetails.upiId = this.upiId.trim();
    } else if (this.paymentMethod === 'netbanking') {
      if (!this.bankName.trim() || !this.accountNumber.trim()) {
        alert('Please fill all net banking details.');
        return;
      }
      paymentDetails.bankName = this.bankName.trim();
      paymentDetails.accountNumber = this.accountNumber.trim();
    } else if (this.paymentMethod === 'cash') {
      // No extra details needed
    } else {
      alert('Invalid payment method selected.');
      return;
    }

    const finalRequest = {
      ...ride,
      paymentMethod: this.paymentMethod,
      paymentDetails,
    };

    try {
      const res = await fetch('http://localhost:8080/ride-requests', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(finalRequest),
      });

      if (res.ok) {
        alert('✅ Ride booked successfully!');
        localStorage.removeItem('rideToPay');
        this.router.navigate(['/rider/ride-request-success']);
      } else {
        // Try to read backend's error message (JSON or plain text)
        let errMsg = '';
        const contentType = res.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
          const errData = await res.json();
          errMsg = errData.message || JSON.stringify(errData);
        } else {
          errMsg = await res.text();
        }
        alert('🚫 Booking failed: ' + errMsg);
      }
    } catch (err) {
      console.error('Network error:', err);
      alert('❌ Network error. Please try again later.');
    }
  }
}
