import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SkillTreeNodeComponent } from './skill-tree-node.component';

describe('SkillTreeNodeComponent', () => {
  let fixture: ComponentFixture<SkillTreeNodeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [SkillTreeNodeComponent] }).compileComponents();
    fixture = TestBed.createComponent(SkillTreeNodeComponent);
    await fixture.whenStable();
  });

  it('renders the supplied node title', () => {
    fixture.componentInstance.title = 'QCM design';
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('QCM design');
  });
});
