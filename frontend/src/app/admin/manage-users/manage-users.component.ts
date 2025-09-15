import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

interface Customer {
  id: number;
  name: string;
  email: string;
}

@Component({
  selector: 'app-manage-users',
  templateUrl: './manage-users.component.html',
  styleUrls: ['./manage-users.component.css']
})
export class ManageUsersComponent implements OnInit {

  customers: Customer[] = [];
  filteredCustomers: Customer[] = [];
  searchKeyword = '';
  loading = false;
  errorMsg = '';

  private apiBase = 'http://localhost:8080';

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit() {
    const admin = localStorage.getItem('loggedInAdmin');
    if (!admin || !JSON.parse(admin)?.email) {
      alert('Please log in as admin first.');
      this.router.navigate(['/admin-login']);
      return;
    }
    this.loadCustomers();
  }

  loadCustomers() {
    this.loading = true;
    this.errorMsg = '';
    this.http.get<Customer[]>(`${this.apiBase}/customers`).subscribe({
      next: (data) => {
        this.customers = data;
        this.filteredCustomers = data;
        this.loading = false;
      },
      error: () => {
        this.errorMsg = 'Unable to load customer list.';
        this.loading = false;
      }
    });
  }

  filterCustomers() {
    const keyword = this.searchKeyword.toLowerCase();
    this.filteredCustomers = this.customers.filter(c =>
      c.email.toLowerCase().includes(keyword)
    );
  }

  viewCustomer(email: string) {
    this.router.navigate(['/admin/view-customer'], { queryParams: { email } });
  }

  editCustomer(id: number) {
    this.router.navigate(['/admin/edit-customer'], { queryParams: { id } });
  }

  deleteCustomer(id: number) {
    if (confirm('Are you sure you want to delete this customer?')) {
      this.http.delete(`${this.apiBase}/customers/${id}`).subscribe({
        next: () => {
          alert('Customer deleted.');
          this.loadCustomers();
        },
        error: () => {
          alert('Failed to delete customer.');
        }
      });
    }
  }
}
