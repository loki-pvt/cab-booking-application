import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule,ReactiveFormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RiderLoginComponent } from './rider-login.component';

describe('RiderLoginComponent', () => {
  let component: RiderLoginComponent;
  let fixture: ComponentFixture<RiderLoginComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RiderLoginComponent],
      imports:[FormsModule,HttpClientTestingModule,ReactiveFormsModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(RiderLoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
