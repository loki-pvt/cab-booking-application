import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule ,ReactiveFormsModule} from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RiderRegisterComponent } from './rider-register.component';

describe('RiderRegisterComponent', () => {
  let component: RiderRegisterComponent;
  let fixture: ComponentFixture<RiderRegisterComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RiderRegisterComponent],
      imports:[FormsModule,HttpClientTestingModule,ReactiveFormsModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(RiderRegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
