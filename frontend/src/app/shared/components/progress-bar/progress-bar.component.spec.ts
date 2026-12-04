import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProgressBarComponent } from './progress-bar.component';

describe('ProgressBarComponent', () => {
  let fixture: ComponentFixture<ProgressBarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [ProgressBarComponent] }).compileComponents();
    fixture = TestBed.createComponent(ProgressBarComponent);
    await fixture.whenStable();
  });

  it('calculates a bounded percentage from its inputs', () => {
    fixture.componentInstance.current = 18;
    fixture.componentInstance.total = 24;
    expect(fixture.componentInstance.percentage).toBe(75);
  });
});
