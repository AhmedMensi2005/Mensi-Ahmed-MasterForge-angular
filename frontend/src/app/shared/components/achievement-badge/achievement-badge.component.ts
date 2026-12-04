import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-achievement-badge',
  standalone: false,
  styleUrl: './achievement-badge.component.css',
  templateUrl: './achievement-badge.component.html',
})
export class AchievementBadgeComponent {
  @Input() label = 'First skill completed';
  @Input() detail = 'Awarded after a passing QCM';
  @Input() level: 'earned' | 'locked' | 'rare' = 'earned';
}
