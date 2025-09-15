import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RideRequestSuccessComponent } from './ride-request-success.component';

describe('RideRequestSuccessComponent', () => {
  let component: RideRequestSuccessComponent;
  let fixture: ComponentFixture<RideRequestSuccessComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RideRequestSuccessComponent],
      imports:[FormsModule,HttpClientTestingModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(RideRequestSuccessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
