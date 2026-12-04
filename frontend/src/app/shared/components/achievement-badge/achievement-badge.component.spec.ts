import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AchievementBadgeComponent } from './achievement-badge.component';

describe('AchievementBadgeComponent', () => {
  let fixture: ComponentFixture<AchievementBadgeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [AchievementBadgeComponent] }).compileComponents();
    fixture = TestBed.createComponent(AchievementBadgeComponent);
    await fixture.whenStable();
  });

  it('renders an earned badge label', () => {
    fixture.componentInstance.label = 'First skill';
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('First skill');
  });
});
