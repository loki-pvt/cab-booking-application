import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { EnterRiderLocationComponent } from './enter-rider-location.component';

describe('EnterRiderLocationComponent', () => {
  let component: EnterRiderLocationComponent;
  let fixture: ComponentFixture<EnterRiderLocationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EnterRiderLocationComponent],
      imports:[FormsModule,HttpClientTestingModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(EnterRiderLocationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
