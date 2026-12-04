import { Component, signal } from '@angular/core';

interface StyleOption {
  id: string;
  label: string;
  title: string;
  description: string;
}

@Component({
  selector: 'app-card-styles-page',
  standalone: false,
  templateUrl: './card-styles-page.component.html',
  styleUrl: './card-styles-page.component.css',
})
export class CardStylesPageComponent {
  readonly appliedStyle = 'dark';
  readonly previewStyle = signal('dark');
  readonly options: StyleOption[] = [
    { id: 'rows', label: 'OPTION 01', title: 'Simple rows', description: 'A quiet list with separators. Keeps attention on the skill name and progress.' },
    { id: 'tiles', label: 'OPTION 02', title: 'Outline tiles', description: 'Compact square tiles. Keeps each skill distinct without decorative details.' },
    { id: 'dark', label: 'OPTION 03', title: 'Graphite blocks', description: 'Graphite surfaces, clearer skill numbering, and a bright progress line for a stronger learning focus.' },
  ];

  chooseStyle(id: string): void {
    this.previewStyle.set(id);
  }
}
