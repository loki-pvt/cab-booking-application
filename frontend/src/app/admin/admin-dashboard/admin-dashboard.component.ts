import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  adminName: string = '';

  constructor(private router: Router) {}

  ngOnInit(): void {
    const adminData = localStorage.getItem('loggedInAdmin');
    if (!adminData) {
      alert('Please login first!');
      this.navigateTo('/'); // Use the public navigation method
      return;
    }

    const admin = JSON.parse(adminData);
    this.adminName = admin?.name || '';
  }

  logout(): void {
    localStorage.clear();
    alert('Logged out successfully!');
    this.navigateTo('/');
  }

  // ✅ Public method for navigation
  navigateTo(path: string): void {
    this.router.navigate([path]);
  }

  dashboardCards = [
    { title: 'Manage Users', link: '/admin/manage-users', btnClass: 'btn-primary' },
    { title: 'Manage Drivers', link: '/admin/manage-drivers', btnClass: 'btn-secondary' },
    { title: 'View Driver Requests', link: '/admin/driver-requests', btnClass: 'btn-dark' },
    { title: 'Check Feedbacks', link: '/admin/feedback', btnClass: 'btn-warning' },
    { title: 'View Analytics', link: '/admin/analytics', btnClass: 'btn-info' },
    { title: 'Check-Rides' , link:'/admin/check-rides' , btnClass: 'btn-danger'}
  ];
}
