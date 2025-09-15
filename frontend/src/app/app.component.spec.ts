import { TestBed } from '@angular/core/testing';
import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { AppRoutingModule } from './app-routing.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';


import { AppComponent } from './app.component';
import { HomeComponent } from './home/home.component';
import { AdminLoginComponent } from './admin/admin-login/admin-login.component';
import { RiderLoginComponent } from './rider/rider-login/rider-login.component';
import { DriverLoginComponent } from './driver/driver-login/driver-login.component';
import { DriverRegisterComponent } from './driver/driver-register/driver-register.component';
import { RiderRegisterComponent } from './rider/rider-register/rider-register.component';
import { AdminDashboardComponent } from './admin/admin-dashboard/admin-dashboard.component';
import { AdminAnalyticsComponent } from './admin/admin-analytics/admin-analytics.component';
import { DriverRequestsComponent } from './admin/driver-requests/driver-requests.component';
import { FeedbackComponent } from './admin/feedback/feedback.component';
import { ManageDriversComponent } from './admin/manage-drivers/manage-drivers.component';
import { ManageUsersComponent } from './admin/manage-users/manage-users.component';
import { ViewCustomerComponent } from './admin/view-customer/view-customer.component';
import { ViewDriverComponent } from './admin/view-driver/view-driver.component';
import { CheckRidesComponent } from './admin/check-rides/check-rides.component';
import { AssignedRidesComponent } from './driver/assigned-rides/assigned-rides.component';
import { CustomerRequestsComponent } from './driver/customer-requests/customer-requests.component';
import { DriverDashboardComponent } from './driver/driver-dashboard/driver-dashboard.component';
import { DriverProfileComponent } from './driver/driver-profile/driver-profile.component';
import { EarningsComponent } from './driver/earnings/earnings.component';
import { EditDriverProfileComponent } from './driver/edit-driver-profile/edit-driver-profile.component';
import { EnterLocationComponent } from './driver/enter-location/enter-location.component';
import { PreviousRidesComponent } from './driver/previous-rides/previous-rides.component';
import { RequestSuccessComponent } from './driver/request-success/request-success.component';
import { RideAcceptSuccessComponent } from './driver/ride-accept-success/ride-accept-success.component';
import { UpdateStatusComponent } from './driver/update-status/update-status.component';
import { WithdrawComponent } from './driver/withdraw/withdraw.component';
import { BookRideComponent } from './rider/book-ride/book-ride.component';
import { EditRiderProfileComponent } from './rider/edit-rider-profile/edit-rider-profile.component';
import { FeedbackRiderComponent } from './rider/feedback-rider/feedback-rider.component';
import { PaymentComponent } from './rider/payment/payment.component';
import { RideHistoryComponent } from './rider/ride-history/ride-history.component';
import { RiderDashboardComponent } from './rider/rider-dashboard/rider-dashboard.component';
import { RideRequestSuccessComponent } from './rider/ride-request-success/ride-request-success.component';
import { RiderProfileComponent } from './rider/rider-profile/rider-profile.component';
import { EnterRiderLocationComponent } from './rider/enter-rider-location/enter-rider-location.component';

describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AppComponent,
        HomeComponent,
        AdminLoginComponent,
        RiderLoginComponent,
        DriverLoginComponent,
        DriverRegisterComponent,
        RiderRegisterComponent,
        AdminDashboardComponent,
        AdminAnalyticsComponent,
        DriverRequestsComponent,
        FeedbackComponent,
        ManageDriversComponent,
        ManageUsersComponent,
        ViewCustomerComponent,
        ViewDriverComponent,
        CheckRidesComponent,
        AssignedRidesComponent,
        CustomerRequestsComponent,
        DriverDashboardComponent,
        DriverProfileComponent,
        EarningsComponent,
        EditDriverProfileComponent,
        EnterLocationComponent,
        PreviousRidesComponent,
        RequestSuccessComponent,
        RideAcceptSuccessComponent,
        UpdateStatusComponent,
        WithdrawComponent,
        BookRideComponent,
        EditRiderProfileComponent,
        FeedbackRiderComponent,
        PaymentComponent,
        RideHistoryComponent,
        RiderDashboardComponent,
        RideRequestSuccessComponent,
        RiderProfileComponent,
        EnterRiderLocationComponent
      ],  
      imports: [BrowserModule,
        AppRoutingModule,
        FormsModule,
        ReactiveFormsModule,
        HttpClientModule
      ]
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it(`should have the 'cab-booking-app' title`, () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app.title).toEqual('cab-booking-app');
  });

  it('should render title', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('cab-booking-app');
  });
});
