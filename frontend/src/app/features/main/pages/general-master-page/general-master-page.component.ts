import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder } from '@angular/forms';
import { Router } from '@angular/router';
import { debounceTime, finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { SkillService } from '../../../../core/services/skill.service';
import {
  PublicRoadmapQuery,
  PublicRoadmapResponse,
  PublicRoadmapSort,
  RoadmapCompletionStatus,
} from '../../models/public-roadmap.model';

const DEFAULT_SORT: PublicRoadmapSort = 'progress,desc';

@Component({
  selector: 'app-general-master-page',
  standalone: false,
  templateUrl: './general-master-page.component.html',
  styleUrl: './general-master-page.component.css',
})
export class GeneralMasterPageComponent implements OnInit {
  private readonly skillService = inject(SkillService);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  private requestId = 0;

  readonly roadmaps = signal<PublicRoadmapResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  readonly filterForm = this.formBuilder.group({
    search: this.formBuilder.nonNullable.control(''),
    status: this.formBuilder.nonNullable.control<'' | RoadmapCompletionStatus>(''),
    minSkills: this.formBuilder.control<string | number | null>(null),
    maxSkills: this.formBuilder.control<string | number | null>(null),
    sort: this.formBuilder.nonNullable.control<PublicRoadmapSort>(DEFAULT_SORT),
  });

  ngOnInit(): void {
    this.filterForm.valueChanges.pipe(
      debounceTime(300),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe(() => this.loadRoadmaps());

    this.loadRoadmaps();
  }

  loadRoadmaps(): void {
    const requestId = ++this.requestId;
    this.loading.set(true);
    this.error.set('');
    this.skillService.listPublicRoadmaps(this.buildQuery()).pipe(
      finalize(() => {
        if (requestId === this.requestId) this.loading.set(false);
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: (roadmaps) => {
        if (requestId === this.requestId) this.roadmaps.set(roadmaps);
      },
      error: (failure: unknown) => {
        if (requestId === this.requestId) this.error.set(
          this.api.getErrorMessage(failure, 'Unable to load public roadmaps. Try again.'),
        );
      },
    });
  }

  resetFilters(): void {
    this.filterForm.reset({
      search: '',
      status: '',
      minSkills: null,
      maxSkills: null,
      sort: DEFAULT_SORT,
    });
  }

  hasActiveFilters(): boolean {
    const value = this.filterForm.getRawValue();
    return value.search.trim() !== ''
      || value.status !== ''
      || this.optionalNumber(value.minSkills) !== undefined
      || this.optionalNumber(value.maxSkills) !== undefined
      || value.sort !== DEFAULT_SORT;
  }

  openRoadmap(roadmap: PublicRoadmapResponse): void {
    void this.router.navigate(['/main/master/roadmaps', roadmap.id]);
  }

  trackRoadmap(_index: number, roadmap: PublicRoadmapResponse): number {
    return roadmap.id;
  }

  private buildQuery(): PublicRoadmapQuery {
    const value = this.filterForm.getRawValue();
    const query: PublicRoadmapQuery = { sort: value.sort };
    const search = value.search.trim();
    if (search) query.search = search;
    if (value.status) query.status = value.status;
    const minSkills = this.optionalNumber(value.minSkills);
    if (minSkills !== undefined) query.minSkills = minSkills;
    const maxSkills = this.optionalNumber(value.maxSkills);
    if (maxSkills !== undefined) query.maxSkills = maxSkills;
    return query;
  }

  private optionalNumber(raw: string | number | null): number | undefined {
    if (typeof raw === 'number') return Number.isFinite(raw) ? raw : undefined;
    if (raw === null) return undefined;
    const trimmed = raw.trim();
    if (!trimmed) return undefined;
    const parsed = Number(trimmed);
    return Number.isFinite(parsed) ? parsed : undefined;
  }
}
