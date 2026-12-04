import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-progress-bar',
  standalone: false,
  styleUrl: './progress-bar.component.css',
  templateUrl: './progress-bar.component.html',
})
export class ProgressBarComponent {
  @Input() label = 'Course progress';
  @Input() current = 0;
  @Input() total = 100;

  get percentage(): number {
    if (this.total <= 0) return 0;
    return Math.min(100, Math.max(0, Math.round((this.current / this.total) * 100)));
  }
}
