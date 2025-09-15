import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-feedback-rider',
  templateUrl: './feedback-rider.component.html',
  styleUrls: ['./feedback-rider.component.css'],
})
export class FeedbackRiderComponent implements OnInit {
  rider: any = null;
  feedbackText = '';
  submitting = false;  // Track submit state to prevent duplicate submissions

  constructor(private router: Router) {}

  ngOnInit() {
    const storedRider = localStorage.getItem('loggedInRider');
    if (!storedRider) {
      alert('Rider not logged in');
      this.router.navigate(['/rider/login']);
      return;
    }
    this.rider = JSON.parse(storedRider);
  }

  submitFeedback() {
    if (!this.feedbackText.trim()) {
      alert('Please enter your feedback before submitting.');
      return;
    }

    if (this.submitting) return;  // Prevent multiple clicks
    this.submitting = true;

    const feedbackData = {
      customerId: this.rider.id,
      customerName: this.rider.name,
      customerEmail: this.rider.email,
      feedback: this.feedbackText.trim(),
    };

    fetch('http://localhost:8080/api/feedback/submit', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(feedbackData),
    })
      .then((response) => {
        this.submitting = false;
        if (response.ok) {
          alert('Thank you for your feedback!');
          this.feedbackText = '';
        } else {
          alert('Failed to submit feedback. Please try again later.');
        }
      })
      .catch((error) => {
        this.submitting = false;
        console.error('Error:', error);
        alert('An error occurred while submitting your feedback.');
      });
  }
}
