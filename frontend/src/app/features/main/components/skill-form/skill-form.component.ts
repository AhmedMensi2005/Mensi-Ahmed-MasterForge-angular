import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnChanges, Output, SimpleChanges, ViewChild, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { SkillDifficulty, SkillPrerequisiteLink, SkillResponse } from '../../models/skill.model';

export interface SkillFormValue {
  title: string;
  description: string;
  difficulty: SkillDifficulty;
  xpReward: number;
  prerequisiteIds: number[];
  finalMasterSkill: boolean;
}

@Component({
  selector: 'app-skill-form',
  standalone: false,
  templateUrl: './skill-form.component.html',
  styleUrl: './skill-form.component.css',
})
export class SkillFormComponent implements OnChanges, AfterViewInit {
  @Input() mode: 'create' | 'edit' = 'create';
  @Input() skill: SkillResponse | null = null;
  @Input() skills: SkillResponse[] = [];
  @Input() prerequisiteLinks: SkillPrerequisiteLink[] = [];
  @Input() hasFinalMasterSkill = false;
  @Input() saving = false;
  @Input() error = '';

  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<SkillFormValue>();

  @ViewChild('skillDialog') private skillDialog?: ElementRef<HTMLDialogElement>;

  private readonly formBuilder = inject(FormBuilder);
  readonly attemptedSubmit = signal(false);
  readonly prerequisitesError = signal('');
  readonly difficulties: SkillDifficulty[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED'];

  readonly form = this.formBuilder.nonNullable.group({
    title: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(150)]],
    description: ['', [Validators.maxLength(5000)]],
    difficulty: this.formBuilder.nonNullable.control<SkillDifficulty>('BEGINNER', Validators.required),
    xpReward: this.formBuilder.nonNullable.control(50, [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]),
    prerequisiteIds: this.formBuilder.nonNullable.control<number[]>([]),
    finalMasterSkill: this.formBuilder.nonNullable.control(false),
  });

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['mode'] || changes['skill'] || changes['skills'] || changes['prerequisiteLinks']) {
      const prerequisiteIds = this.skill
        ? this.prerequisiteLinks.filter((link) => link.skillId === this.skill!.id).map((link) => link.prerequisiteSkillId)
        : [];
      this.form.reset(this.skill ? {
        title: this.skill.title,
        description: this.skill.description ?? '',
        difficulty: this.skill.difficulty,
        xpReward: this.skill.xpReward,
        prerequisiteIds,
        finalMasterSkill: this.skill.finalMasterSkill,
      } : {
        title: '', description: '', difficulty: 'BEGINNER' as SkillDifficulty, xpReward: 50,
        prerequisiteIds: [], finalMasterSkill: false,
      }, { emitEvent: false });
      this.attemptedSubmit.set(false);
    }
    this.prerequisitesError.set('');
    if (this.saving) {
      this.form.disable({ emitEvent: false });
    } else {
      this.form.enable({ emitEvent: false });
      const anotherFinalExists = this.hasFinalMasterSkill && !this.skill?.finalMasterSkill;
      if (anotherFinalExists) this.form.controls.finalMasterSkill.disable({ emitEvent: false });
    }
  }

  ngAfterViewInit(): void {
    this.skillDialog?.nativeElement.showModal();
  }

  togglePrerequisite(skillId: number, checked: boolean): void {
    const selected = new Set(this.form.controls.prerequisiteIds.value);
    if (checked) selected.add(skillId);
    else selected.delete(skillId);
    this.form.controls.prerequisiteIds.setValue([...selected]);
    this.prerequisitesError.set('');
  }

  canMarkFinal(): boolean {
    if (this.hasFinalMasterSkill && !this.skill?.finalMasterSkill) return false;
    const selectedIds = this.form.controls.prerequisiteIds.value;
    if (this.skills.length === 0) return true;

    const prerequisitesBySkill = new Map<number, number[]>();
    for (const link of this.prerequisiteLinks) {
      const prerequisites = prerequisitesBySkill.get(link.skillId) ?? [];
      prerequisites.push(link.prerequisiteSkillId);
      prerequisitesBySkill.set(link.skillId, prerequisites);
    }

    const covered = new Set<number>();
    if (this.skill) covered.add(this.skill.id);
    const pending = [...selectedIds];
    while (pending.length > 0) {
      const id = pending.pop()!;
      if (covered.has(id)) continue;
      covered.add(id);
      pending.push(...(prerequisitesBySkill.get(id) ?? []));
    }

    return this.skills.every((skill) => covered.has(skill.id)) &&
      (!this.skill || this.skill.position === Math.max(0, ...this.skills.map((skill) => skill.position)));
  }

  onDialogClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeDialog();
  }

  onDialogCancel(event: Event): void {
    if (this.saving) event.preventDefault();
  }

  closeDialog(): void {
    if (!this.saving) this.skillDialog?.nativeElement.close();
  }

  submitForm(): void {
    this.attemptedSubmit.set(true);
    this.form.markAllAsTouched();
    this.prerequisitesError.set('');
    if (this.form.invalid || this.saving) return;

    const values = this.form.getRawValue();
    if (values.finalMasterSkill && !this.canMarkFinal()) {
      this.prerequisitesError.set(this.hasFinalMasterSkill && !this.skill?.finalMasterSkill
        ? 'This SkillTree already has a final master skill. The backend does not allow adding another skill after it.'
        : 'To mark this as the final master skill, it must be last and its prerequisite paths must include every existing skill.');
      return;
    }

    this.submitted.emit({
      ...values,
      title: values.title.trim(),
      description: values.description.trim(),
    });
  }
}
