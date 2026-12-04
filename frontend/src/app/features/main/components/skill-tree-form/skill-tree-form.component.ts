import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnChanges, Output, SimpleChanges, ViewChild, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ClassVisibility } from '../../models/learning-class.model';
import { MasterTreeResponse } from '../../models/master-tree.model';

export interface SkillTreeFormValue {
  title: string;
  description: string;
  visibility: ClassVisibility;
}

@Component({
  selector: 'app-skill-tree-form',
  standalone: false,
  templateUrl: './skill-tree-form.component.html',
  styleUrl: './skill-tree-form.component.css',
})
export class SkillTreeFormComponent implements OnChanges, AfterViewInit {
  @Input() mode: 'create' | 'edit' = 'create';
  @Input() tree: MasterTreeResponse | null = null;
  @Input() saving = false;
  @Input() error = '';

  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<SkillTreeFormValue>();

  @ViewChild('formDialog') private formDialog?: ElementRef<HTMLDialogElement>;

  private readonly formBuilder = inject(FormBuilder);
  readonly attemptedSubmit = signal(false);

  readonly form = this.formBuilder.nonNullable.group({
    title: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(150)]],
    description: ['', [Validators.maxLength(5000)]],
    visibility: this.formBuilder.nonNullable.control<ClassVisibility>('PRIVATE', Validators.required),
  });

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['mode'] || changes['tree']) {
      this.form.reset({
        title: this.tree?.title ?? '',
        description: this.tree?.description ?? '',
        visibility: this.tree?.visibility ?? 'PRIVATE',
      });
      this.attemptedSubmit.set(false);
    }
  }

  ngAfterViewInit(): void {
    this.formDialog?.nativeElement.showModal();
  }

  closeDialog(): void {
    if (!this.saving) this.formDialog?.nativeElement.close();
  }

  onDialogClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeDialog();
  }

  onDialogCancel(event: Event): void {
    if (this.saving) event.preventDefault();
  }

  submitForm(): void {
    this.attemptedSubmit.set(true);
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving) return;

    const values = this.form.getRawValue();
    this.submitted.emit({
      title: values.title.trim(),
      description: values.description.trim(),
      visibility: values.visibility,
    });
  }
}
