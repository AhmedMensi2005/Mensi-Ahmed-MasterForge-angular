import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-skill-card',
  standalone: false,
  styleUrl: './skill-card.component.css',
  templateUrl: './skill-card.component.html',
})
export class SkillCardComponent {
  @Input() title = 'TypeScript foundations';
  @Input() description = 'Types, narrowing, and readable function signatures.';
  @Input() xp = 120;
  @Input() status: 'locked' | 'available' | 'in-progress' | 'completed' = 'available';
  @Output() open = new EventEmitter<string>();
}
