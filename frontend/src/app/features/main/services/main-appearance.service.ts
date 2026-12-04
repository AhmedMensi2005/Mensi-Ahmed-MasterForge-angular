import { Injectable, signal } from '@angular/core';
import { SkillCardVariant } from '../../../shared/models/skill-card-variant';

@Injectable({ providedIn: 'root' })
export class MainAppearanceService {
  readonly skillCardStyle = signal<SkillCardVariant>('graphite');

  setSkillCardStyle(style: SkillCardVariant): void {
    this.skillCardStyle.set(style);
  }
}
