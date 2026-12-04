import { Component, inject, signal } from '@angular/core';
import { MainAppearanceService } from '../../services/main-appearance.service';

interface GeneralSkill {
  number: string;
  title: string;
  description: string;
  category: string;
  progress: number;
  state: 'in-progress' | 'available' | 'completed';
}

@Component({
  selector: 'app-general-master-page',
  standalone: false,
  templateUrl: './general-master-page.component.html',
  styleUrl: './general-master-page.component.css',
})
export class GeneralMasterPageComponent {
  readonly appearance = inject(MainAppearanceService);
  readonly selectedSkill = signal<string | null>(null);
  readonly skills: GeneralSkill[] = [
    {
      number: '01',
      title: 'Critical thinking',
      description: 'Break down complex questions and evaluate evidence.',
      category: 'THINKING',
      progress: 68,
      state: 'in-progress',
    },
    {
      number: '02',
      title: 'Communication',
      description: 'Share ideas clearly in writing, discussion, and presentations.',
      category: 'COLLABORATION',
      progress: 42,
      state: 'in-progress',
    },
    {
      number: '03',
      title: 'Digital literacy',
      description: 'Use digital tools and information with confidence.',
      category: 'DIGITAL',
      progress: 0,
      state: 'available',
    },
    {
      number: '04',
      title: 'Creative problem solving',
      description: 'Explore possibilities and build practical solutions.',
      category: 'THINKING',
      progress: 100,
      state: 'completed',
    },
  ];

  selectSkill(title: string): void {
    this.selectedSkill.set(title);
  }
}
