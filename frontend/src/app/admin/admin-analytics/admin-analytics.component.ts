import { Component } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Chart } from 'chart.js/auto';

@Component({
  selector: 'app-admin-analytics',
  templateUrl: './admin-analytics.component.html',
  styleUrls: ['./admin-analytics.component.css']
})
export class AdminAnalyticsComponent {
  driverId: number | null = null;
  dailyData: any = null;
  weeklyData: any = null;
  monthlyData: any = null;
  errorMessage: string | null = null; // For displaying backend errors

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  loadAnalytics() {
    this.errorMessage = null; // Clear previous errors

    if (!this.driverId) {
      this.errorMessage = 'Please enter a driver ID.';
      return;
    }

    this.http.get<any>(`${this.apiBase}/rides/${this.driverId}/analytics`).subscribe({
      next: (data) => {
        this.dailyData = data.daily;
        this.weeklyData = data.weekly;
        this.monthlyData = data.monthly;

        setTimeout(() => {
          this.renderChart('dailyChart', 'Daily Earnings', this.dailyData);
          this.renderChart('weeklyChart', 'Weekly Earnings', this.weeklyData);
          this.renderChart('monthlyChart', 'Monthly Earnings', this.monthlyData);
        });
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error:', err);

        // If backend sent a custom message, show it
        if (err.error && err.error.message) {
          this.errorMessage = err.error.message;
        } 
        // If backend sent plain text
        else if (typeof err.error === 'string') {
          this.errorMessage = err.error;
        } 
        // Fallback generic
        else {
          this.errorMessage = 'Failed to fetch analytics. Please try again.';
        }
      }
    });
  }

  renderChart(canvasId: string, title: string, dataMap: any) {
    const labels = Object.keys(dataMap || {});
    const values = Object.values(dataMap || {});

    const ctx = document.getElementById(canvasId) as HTMLCanvasElement;
    if (!ctx) return;

    const existingChart = Chart.getChart(ctx);
    if (existingChart) existingChart.destroy();

    new Chart(ctx, {
      type: 'bar',
      data: {
        labels,
        datasets: [{
          label: title,
          data: values,
          backgroundColor: 'rgba(0, 123, 255, 0.5)',
          borderColor: 'rgba(0, 123, 255, 1)',
          borderWidth: 1
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          y: {
            beginAtZero: true,
            title: { display: true, text: 'Earnings (₹)' }
          },
          x: {
            title: { display: true, text: 'Time' }
          }
        },
        plugins: {
          legend: { display: false },
          title: { display: true, text: title }
        }
      }
    });
  }
}
