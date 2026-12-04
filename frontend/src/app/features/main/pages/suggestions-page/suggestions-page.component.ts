import { Component, inject } from '@angular/core';
import { SkillCardVariant } from '../../../../shared/models/skill-card-variant';
import { MainAppearanceService } from '../../services/main-appearance.service';

interface StyleSuggestion {
  id: SkillCardVariant;
  label: string;
  title: string;
  description: string;
}

@Component({
  selector: 'app-suggestions-page',
  standalone: false,
  templateUrl: './suggestions-page.component.html',
  styleUrl: './suggestions-page.component.css',
})
export class SuggestionsPageComponent {
  readonly appearance = inject(MainAppearanceService);
  readonly suggestions: StyleSuggestion[] = [
    {
      id: 'rows',
      label: 'OPTION 01',
      title: 'Simple rows',
      description: 'A quieter list with separators and a slim progress line.',
    },
    {
      id: 'tiles',
      label: 'OPTION 02',
      title: 'Outline tiles',
      description: 'Light tiles with a single lime accent and clear spacing.',
    },
    {
      id: 'graphite',
      label: 'OPTION 03',
      title: 'Graphite blocks',
      description: 'Graphite surfaces, lime numbering, and a bright progress bar.',
    },
  ];

  applyStyle(style: SkillCardVariant): void {
    this.appearance.setSkillCardStyle(style);
  }

  isApplied(style: SkillCardVariant): boolean {
    return this.appearance.skillCardStyle() === style;
  }
}
