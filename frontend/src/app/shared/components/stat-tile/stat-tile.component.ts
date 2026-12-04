import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-stat-tile',
  standalone: false,
  templateUrl: './stat-tile.component.html',
  styleUrl: './stat-tile.component.css',
})
export class StatTileComponent {
  @Input() label = 'Skills completed';
  @Input() value = '18 / 24';
  @Input() context = 'Across your current class';
}
