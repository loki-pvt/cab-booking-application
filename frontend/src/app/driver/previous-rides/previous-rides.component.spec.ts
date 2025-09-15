import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { PreviousRidesComponent } from './previous-rides.component';

describe('PreviousRidesComponent', () => {
  let component: PreviousRidesComponent;
  let fixture: ComponentFixture<PreviousRidesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [PreviousRidesComponent],
      imports:[FormsModule,HttpClientTestingModule]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(PreviousRidesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
