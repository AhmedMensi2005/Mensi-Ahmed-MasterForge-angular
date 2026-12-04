import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StatTileComponent } from './stat-tile.component';

describe('StatTileComponent', () => {
  let fixture: ComponentFixture<StatTileComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [StatTileComponent] }).compileComponents();
    fixture = TestBed.createComponent(StatTileComponent);
    await fixture.whenStable();
  });

  it('renders the supplied value', () => {
    fixture.componentInstance.value = '640 XP';
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('640 XP');
  });
});
