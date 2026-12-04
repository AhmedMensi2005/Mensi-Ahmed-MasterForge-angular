import { Component, EventEmitter, Input, Output } from '@angular/core';
import { SkillCardVariant } from '../../models/skill-card-variant';

@Component({
  selector: 'app-skill-card',
  standalone: false,
  styleUrl: './skill-card.component.css',
  templateUrl: './skill-card.component.html',
})
export class SkillCardComponent {
  @Input() title = 'TypeScript foundations';
  @Input() description = 'Types, narrowing, and readable function signatures.';
  @Input() category = 'DEVELOPMENT';
  @Input() number = '01';
  @Input() progress = 0;
  @Input() variant: SkillCardVariant = 'graphite';
  @Input() status: 'locked' | 'available' | 'in-progress' | 'completed' = 'available';
  @Output() open = new EventEmitter<string>();

  get actionLabel(): string {
    if (this.status === 'locked') return 'Locked';
    if (this.status === 'completed') return 'Review';
    if (this.status === 'in-progress') return 'Continue';
    return 'Explore';
  }
}
