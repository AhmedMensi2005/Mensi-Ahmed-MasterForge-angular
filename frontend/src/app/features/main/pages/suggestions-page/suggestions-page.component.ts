import { Component, inject, signal } from '@angular/core';
import { SkillCardVariant } from '../../../../shared/models/skill-card-variant';
import { MainAppearanceService } from '../../services/main-appearance.service';

interface StyleSuggestion {
  id: SkillCardVariant;
  label: string;
  title: string;
  description: string;
}

type ListingIdeaId = 'ledger' | 'register' | 'dispatch' | 'folio';

interface ListingIdea {
  id: ListingIdeaId;
  number: string;
  title: string;
  description: string;
  note: string;
}

interface SkillTreePreview {
  title: string;
  description: string;
  visibility: 'PRIVATE' | 'PUBLIC';
}

@Component({
  selector: 'app-suggestions-page',
  standalone: false,
  templateUrl: './suggestions-page.component.html',
  styleUrl: './suggestions-page.component.css',
})
export class SuggestionsPageComponent {
  readonly appearance = inject(MainAppearanceService);
  readonly selectedListingIdea = signal<ListingIdeaId | null>(null);
  readonly listingIdeas: ListingIdea[] = [
    {
      id: 'ledger',
      number: '01',
      title: 'The Ledger',
      description: 'A tight, scannable index with the title first and visibility kept quiet.',
      note: 'Best when the class has many SkillTrees.',
    },
    {
      id: 'register',
      number: '02',
      title: 'The Register',
      description: 'Large titles and a split description column give every learning path more room.',
      note: 'Best when descriptions help learners choose.',
    },
    {
      id: 'dispatch',
      number: '03',
      title: 'The Dispatch',
      description: 'A graphite surface with lime markers gives the list a focused, technical tone.',
      note: 'Best for a bold MasterForge signature.',
    },
    {
      id: 'folio',
      number: '04',
      title: 'The Folio',
      description: 'Asymmetric index marks and open space make each SkillTree feel like a separate brief.',
      note: 'Best for a small, carefully curated collection.',
    },
  ];
  readonly previewTrees: SkillTreePreview[] = [
    {
      title: 'Web Foundations',
      description: 'Build the essentials for creating accessible, responsive interfaces.',
      visibility: 'PRIVATE',
    },
    {
      title: 'Interaction Design',
      description: 'Turn research insights into clear, usable product flows.',
      visibility: 'PUBLIC',
    },
    {
      title: 'Data Structures',
      description: 'Choose practical ways to organize information and solve problems.',
      visibility: 'PRIVATE',
    },
  ];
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

  chooseListingIdea(idea: ListingIdeaId): void {
    this.selectedListingIdea.set(idea);
  }

  listingIdeaTitle(id: ListingIdeaId): string {
    return this.listingIdeas.find((idea) => idea.id === id)?.title ?? '';
  }
}
