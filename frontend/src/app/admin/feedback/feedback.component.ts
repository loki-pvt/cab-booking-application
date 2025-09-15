import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface Feedback {
  feedback: string;
  feedbackTime: string;
  customerName: string;
  customerEmail: string;
}

@Component({
  selector: 'app-feedback',
  templateUrl: './feedback.component.html',
  styleUrls: ['./feedback.component.css']
})
export class FeedbackComponent implements OnInit {

  feedbacks: Feedback[] = [];
  loading = false;
  errorMsg = '';

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.loadFeedbacks();
  }

  loadFeedbacks() {
    this.loading = true;
    this.errorMsg = '';

    this.http.get<Feedback[]>(`${this.apiBase}/api/feedback/all`).subscribe({
      next: (data) => {
        this.feedbacks = data;
        this.loading = false;
      },
      error: () => {
        this.errorMsg = 'Failed to load feedbacks.';
        this.loading = false;
      }
    });
  }
}
