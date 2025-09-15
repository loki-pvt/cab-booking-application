import { Component, OnInit, AfterViewInit } from '@angular/core';
import { Router } from '@angular/router';
import * as L from 'leaflet';

delete (L.Icon.Default.prototype as any)._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'assets/marker-icon-2x.png',
  iconUrl: 'assets/marker-icon.png',
  shadowUrl: 'assets/marker-shadow.png'
});

type CabType = 'mini' | 'sedan' | 'suv';

@Component({
  selector: 'app-book-ride',
  templateUrl: './book-ride.component.html',
  styleUrls: ['./book-ride.component.css'],
})
export class BookRideComponent implements OnInit, AfterViewInit {
  pickup = '';
  drop = '';
  passengers: number | null = null;
  cabType: CabType | '' = '';

  distanceDisplay = '';
  currentLocationText = 'Loading current location...';

  map!: L.Map;
  currentMarker!: L.Marker;
  routeLine!: L.GeoJSON<any>;
  pickupMarker!: L.Marker;
  dropMarker!: L.Marker;

  lastRideDetails: any = {};

  opencageKey = '4cca5ca8d8b6498d9d088c9825365a28'; // OpenCage API key
  orsKey = 'eyJvcmciOiI1YjNjZTM1OTc4NTExMTAwMDFjZjYyNDgiLCJpZCI6ImJmNWZmOGFhZDJiNjRiODM4Y2ExNThkNjRhYTg0NTNmIiwiaCI6Im11cm11cjY0In0='; // OpenRouteService key

  cabDetails: Record<CabType, { rate: number; max: number }> = {
    mini: { rate: 10, max: 4 },
    sedan: { rate: 12, max: 6 },
    suv: { rate: 15, max: 8 },
  };

  storedData: any;

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.storedData = JSON.parse(localStorage.getItem('riderLocation') || '{}');

    if (!this.storedData.pincode) {
      alert('⚠️ riderLocation not found in localStorage.');
      this.currentLocationText = 'Location data missing.';
      return;
    }

    const fullAddr = `${this.storedData.address || ''}, ${this.storedData.city || ''}, ${this.storedData.state || ''}, ${this.storedData.pincode}`;
    this.currentLocationText = `📍 Current Location: ${fullAddr}`;
  }

  ngAfterViewInit(): void {
    if (!this.storedData?.pincode) return;

    fetch(`https://api.opencagedata.com/geocode/v1/json?q=${this.storedData.pincode}&key=${this.opencageKey}`)
      .then((res) => res.json())
      .then((data) => {
        const { lat, lng } = data.results[0].geometry;

        this.map = L.map('map').setView([lat, lng], 14);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          attribution: '© OpenStreetMap contributors',
        }).addTo(this.map);

        this.currentMarker = L.marker([lat, lng])
          .addTo(this.map)
          .bindPopup('Current Location')
          .openPopup();

        setTimeout(() => this.map.invalidateSize(), 0);
      })
      .catch((err) => {
        console.error(err);
        alert('❌ Failed to load map location.');
      });
  }

  // ===========================
  // Get route directly from ORS
  // ===========================
  async onGetRoute() {
    if (!this.pickup.trim() || !this.drop.trim() || !this.cabType || !this.passengers || this.passengers <= 0) {
      alert('⚠️ Please fill all fields correctly.');
      return;
    }

    if (this.passengers > this.cabDetails[this.cabType].max) {
      alert(`❗ ${this.cabType.toUpperCase()} supports only ${this.cabDetails[this.cabType].max} passengers.`);
      return;
    }

    const pickupLoc = await this.getLatLng(this.pickup);
    const dropLoc = await this.getLatLng(this.drop);

    if (!pickupLoc || !dropLoc) {
      alert('❌ Could not locate one or both addresses.');
      return;
    }

    if (this.routeLine) this.map.removeLayer(this.routeLine);
    if (this.pickupMarker) this.map.removeLayer(this.pickupMarker);
    if (this.dropMarker) this.map.removeLayer(this.dropMarker);

    this.pickupMarker = L.marker([pickupLoc.lat, pickupLoc.lng]).addTo(this.map).bindPopup('Pickup').openPopup();
    this.dropMarker = L.marker([dropLoc.lat, dropLoc.lng]).addTo(this.map).bindPopup('Drop');

    try {
      const orsUrl = 'https://api.openrouteservice.org/v2/directions/driving-car/geojson';
      const response = await fetch(orsUrl, {
        method: 'POST',
        headers: {
          'Authorization': this.orsKey,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          coordinates: [
            [pickupLoc.lng, pickupLoc.lat],
            [dropLoc.lng, dropLoc.lat]
          ]
        })
      });

      if (!response.ok) {
        alert('🚫 Failed to fetch route from ORS.');
        return;
      }

      const routeData = await response.json();

      if (!routeData.features || routeData.features.length === 0) {
        alert('🚫 No route found.');
        return;
      }

      const distanceKm = routeData.features[0].properties.summary.distance / 1000;
      const distance = distanceKm.toFixed(2);
      const fare = (this.cabDetails[this.cabType].rate * distanceKm).toFixed(2);

      this.routeLine = L.geoJSON(routeData, { style: { color: 'blue', weight: 4 } }).addTo(this.map);
      this.map.fitBounds(this.routeLine.getBounds());

      this.distanceDisplay = `Distance: ${distance} km | Fare: ₹${fare}`;

      this.lastRideDetails = {
        pickup: this.pickup,
        drop: this.drop,
        passengers: this.passengers,
        cabType: this.cabType,
        distance: parseFloat(distance),
        totalFare: parseFloat(fare),
      };
    } catch (error) {
      console.error(error);
      alert('❌ Error fetching route from ORS.');
    }
  }

  private async getLatLng(location: string): Promise<{ lat: number; lng: number } | null> {
    const res = await fetch(
      `https://api.opencagedata.com/geocode/v1/json?q=${encodeURIComponent(location)}&key=${this.opencageKey}`
    );
    const data = await res.json();
    if (data.results && data.results.length > 0) {
      return data.results[0].geometry;
    }
    return null;
  }

  async goToPayment() {
    if (!this.lastRideDetails.pickup || !this.lastRideDetails.drop || !this.lastRideDetails.totalFare) {
      alert("❌ Please calculate route first by clicking 'Get Route'.");
      return;
    }

    const rider = JSON.parse(localStorage.getItem('loggedInRider') || '{}');
    if (!rider.id || !rider.name || !rider.phone) {
      alert('⚠️ Rider details not found in localStorage.');
      return;
    }

    const rideDetailsForPayment = {
      customerId: rider.id,
      customerName: rider.name,
      customerEmail: rider.email,
      customerPhone: rider.phone,
      vehicleType: this.lastRideDetails.cabType,
      passengerCount: this.lastRideDetails.passengers,
      pickupLocation: this.lastRideDetails.pickup,
      dropLocation: this.lastRideDetails.drop,
      totalFare: this.lastRideDetails.totalFare,
      distance: this.lastRideDetails.distance,
    };

    localStorage.setItem('rideToPay', JSON.stringify(rideDetailsForPayment));
    this.router.navigate(['/rider/payment']);
  }

  async submitRide() {
    const rider = JSON.parse(localStorage.getItem('loggedInRider') || '{}');
    if (!rider.id || !rider.name || !rider.phone) {
      alert('⚠️ Rider details not found in localStorage.');
      return;
    }

    if (!this.lastRideDetails.pickup || !this.lastRideDetails.drop || !this.lastRideDetails.totalFare) {
      alert("❌ Please calculate route first by clicking 'Get Route'.");
      return;
    }

    const rideRequest = {
      customerId: rider.id,
      customerName: rider.name,
      customerEmail: rider.email,
      customerPhone: rider.phone,
      vehicleType: this.lastRideDetails.cabType,
      passengerCount: this.lastRideDetails.passengers,
      pickupLocation: this.lastRideDetails.pickup,
      dropLocation: this.lastRideDetails.drop,
      totalFare: this.lastRideDetails.totalFare,
      status: 'PENDING',
      distance: this.lastRideDetails.distance,
    };

    try {
      const res = await fetch('http://localhost:8080/ride-requests', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(rideRequest),
      });

      if (res.ok) {
        alert('✅ Ride booked successfully!');
        this.router.navigate(['/rider/ride-request-success']);
      } else {
        const errMsg = await res.text();
        alert('🚫 Booking failed: ' + errMsg);
      }
    } catch (error) {
      console.error(error);
      alert('❌ Network error.');
    }
  }
}
