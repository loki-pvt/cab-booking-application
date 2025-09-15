import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-ride-request-success',
  templateUrl: './ride-request-success.component.html',
  styleUrls: ['./ride-request-success.component.css']
})
export class RideRequestSuccessComponent {
  constructor(private router: Router) {}

  goToDashboard() {
    this.router.navigate(['/rider/rider-dashboard']);
  }
}
