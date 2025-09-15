import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { AssignedRidesComponent } from './assigned-rides.component';

describe('AssignedRidesComponent', () => {
  let component: AssignedRidesComponent;
  let fixture: ComponentFixture<AssignedRidesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AssignedRidesComponent],
      imports:[FormsModule,HttpClientTestingModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(AssignedRidesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
