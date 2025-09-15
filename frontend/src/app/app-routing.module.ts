
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

// Import your components
import { HomeComponent } from './home/home.component';
import { AdminLoginComponent } from './admin/admin-login/admin-login.component';
import { RiderLoginComponent } from './rider/rider-login/rider-login.component';
import { DriverLoginComponent } from './driver/driver-login/driver-login.component';
import { DriverRegisterComponent } from './driver/driver-register/driver-register.component';
import { RiderRegisterComponent } from './rider/rider-register/rider-register.component';
import { AdminDashboardComponent } from './admin/admin-dashboard/admin-dashboard.component';
import { AdminAnalyticsComponent } from './admin/admin-analytics/admin-analytics.component';
import { DriverRequestsComponent } from './admin/driver-requests/driver-requests.component';
import { CheckRidesComponent } from './admin/check-rides/check-rides.component';
import { FeedbackComponent } from './admin/feedback/feedback.component';
import { ManageDriversComponent } from './admin/manage-drivers/manage-drivers.component';
import { ManageUsersComponent } from './admin/manage-users/manage-users.component';
import { ViewCustomerComponent } from './admin/view-customer/view-customer.component';
import { ViewDriverComponent } from './admin/view-driver/view-driver.component';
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
// Add all other components here

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'admin-login', component: AdminLoginComponent },
  { path: 'admin-dashboard', component:AdminDashboardComponent},
  { path: 'rider-login', component: RiderLoginComponent },
  { path: 'driver-login', component: DriverLoginComponent },
  { path: 'driver-register', component: DriverRegisterComponent },
  { path: 'admin/analytics', component: AdminAnalyticsComponent },
  { path: 'rider-register', component: RiderRegisterComponent },
  { path: 'admin/driver-requests', component: DriverRequestsComponent },
  { path: 'admin/feedback', component: FeedbackComponent },
  { path: 'admin/manage-drivers', component: ManageDriversComponent },
  { path: 'admin/manage-users', component: ManageUsersComponent },
  { path: 'admin/view-customer', component: ViewCustomerComponent },
  { path: 'admin/view-driver', component: ViewDriverComponent },
  { path: 'admin/check-rides', component: CheckRidesComponent },
  { path: 'driver/assigned-rides', component: AssignedRidesComponent },
  { path: 'driver/customer-requests', component: CustomerRequestsComponent },
  { path: 'driver-dashboard', component: DriverDashboardComponent },
  { path: 'driver/profile', component: DriverProfileComponent },
  { path: 'driver/earnings', component: EarningsComponent },
  { path: 'driver/edit-profile', component: EditDriverProfileComponent },
  { path: 'driver/enter-location', component: EnterLocationComponent },
  { path: 'driver/previous-rides', component: PreviousRidesComponent },
  { path: 'driver/request-success', component: RequestSuccessComponent },
  { path: 'driver/ride-accept-success', component: RideAcceptSuccessComponent },
  { path: 'driver/update-status', component: UpdateStatusComponent },
  { path: 'driver/withdraw', component: WithdrawComponent },
  { path: 'rider/book-ride', component: BookRideComponent},
  { path: 'rider/edit-rider-profile', component: EditRiderProfileComponent},
  { path: 'rider/enter-location', component: EnterLocationComponent},
  { path: 'rider/feedback-rider', component: FeedbackRiderComponent},
  { path: 'rider/payment', component: PaymentComponent},
  { path: 'rider/ride-history', component: RideHistoryComponent},
  { path: 'rider/rider-dashboard', component: RiderDashboardComponent},
  { path: 'rider/ride-request-success', component:RideRequestSuccessComponent},
  { path: 'rider/rider-profile', component:RiderProfileComponent},
  { path: 'rider/enter-rider-location', component:EnterRiderLocationComponent}
  // Add your other paths
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}






















