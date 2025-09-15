import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { EnterLocationComponent } from './enter-location.component';

describe('EnterLocationComponent', () => {
  let component: EnterLocationComponent;
  let fixture: ComponentFixture<EnterLocationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EnterLocationComponent],
      imports:[HttpClientTestingModule,FormsModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(EnterLocationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
