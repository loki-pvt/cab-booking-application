import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NgForm } from '@angular/forms';

@Component({
  selector: 'app-edit-rider-profile',
  templateUrl: './edit-rider-profile.component.html',
  styleUrls: ['./edit-rider-profile.component.css']
})
export class EditRiderProfileComponent implements OnInit {
  rider: any = {
    id: null,
    name: '',
    email: '',
    phone: '',
    emergencyContact1: '',
    emergencyContact2: ''
  };

  constructor(private router: Router) {}

  ngOnInit(): void {
    const storedRider = localStorage.getItem('loggedInRider');
    if (!storedRider) {
      alert('Please login first!');
      this.router.navigate(['/rider/login']);
      return;
    }
    this.rider = JSON.parse(storedRider);
  }

  onSubmit(form: NgForm) {
    if (!form.valid) return;

    const updatedRider = {
      ...this.rider,
      name: form.value.name,
      phone: form.value.phone,
      emergencyContact1: form.value.emergencyContact1,
      emergencyContact2: form.value.emergencyContact2
    };

    fetch(`http://localhost:8080/customers/${this.rider.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(updatedRider)
    })
    .then(res => {
      if (res.ok) {
        alert('Profile updated successfully!');
        localStorage.setItem('loggedInRider', JSON.stringify(updatedRider));
        this.router.navigate(['/rider/rider-profile']);
        return Promise.resolve();
      } else {
        return res.text().then(err => { throw new Error(err); });
      }
    })
    .catch(err => {
      alert('Update failed: ' + err.message);
      console.error(err);
    });
  }
}
