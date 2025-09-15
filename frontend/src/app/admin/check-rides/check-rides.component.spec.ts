import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CheckRidesComponent } from './check-rides.component';

describe('CheckRidesComponent', () => {
  let component: CheckRidesComponent;
  let fixture: ComponentFixture<CheckRidesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CheckRidesComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(CheckRidesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
