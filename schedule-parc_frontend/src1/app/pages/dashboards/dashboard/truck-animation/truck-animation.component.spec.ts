import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TruckAnimationComponent } from './truck-animation.component';

describe('TruckAnimationComponent', () => {
  let component: TruckAnimationComponent;
  let fixture: ComponentFixture<TruckAnimationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TruckAnimationComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TruckAnimationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
