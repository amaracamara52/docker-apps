import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EvolutionGraphiqueComponent } from './evolution-graphique.component';

describe('EvolutionGraphiqueComponent', () => {
  let component: EvolutionGraphiqueComponent;
  let fixture: ComponentFixture<EvolutionGraphiqueComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EvolutionGraphiqueComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EvolutionGraphiqueComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
