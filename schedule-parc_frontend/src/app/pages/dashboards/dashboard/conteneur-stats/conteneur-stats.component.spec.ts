import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConteneurStatsComponent } from './conteneur-stats.component';

describe('ConteneurStatsComponent', () => {
  let component: ConteneurStatsComponent;
  let fixture: ComponentFixture<ConteneurStatsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ConteneurStatsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ConteneurStatsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
