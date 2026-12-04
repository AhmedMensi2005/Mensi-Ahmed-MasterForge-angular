import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SkillCardComponent } from './skill-card.component';

describe('SkillCardComponent', () => {
  let fixture: ComponentFixture<SkillCardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [SkillCardComponent] }).compileComponents();
    fixture = TestBed.createComponent(SkillCardComponent);
    await fixture.whenStable();
  });

  it('renders the supplied skill title', () => {
    fixture.componentRef.setInput('title', 'Skill trees');
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Skill trees');
  });
});
