import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RiderProfileComponent } from './rider-profile.component';

describe('RiderProfileComponent', () => {
  let component: RiderProfileComponent;
  let fixture: ComponentFixture<RiderProfileComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RiderProfileComponent],
      imports:[FormsModule,HttpClientTestingModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(RiderProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
