import { Component, EventEmitter, Input, Output } from '@angular/core';
import { PublicRoadmapResponse } from '../../models/public-roadmap.model';

@Component({
  selector: 'app-public-roadmap-card',
  standalone: false,
  templateUrl: './public-roadmap-card.component.html',
  styleUrl: './public-roadmap-card.component.css',
})
export class PublicRoadmapCardComponent {
  @Input({ required: true }) roadmap!: PublicRoadmapResponse;
  @Input() index = 0;
  @Output() openRequested = new EventEmitter<PublicRoadmapResponse>();

  get number(): string {
    return String(this.index + 1).padStart(2, '0');
  }

  get statusLabel(): string {
    switch (this.roadmap.progressStatus) {
      case 'COMPLETED':
        return 'Completed';
      case 'IN_PROGRESS':
        return 'In progress';
      default:
        return 'Not started';
    }
  }

  openRoadmap(): void {
    this.openRequested.emit(this.roadmap);
  }
}
