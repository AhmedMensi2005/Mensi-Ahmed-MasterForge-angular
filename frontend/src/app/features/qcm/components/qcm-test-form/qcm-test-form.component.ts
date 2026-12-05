import { Component, DestroyRef, EventEmitter, Input, OnInit, Output, inject, signal } from '@angular/core';
import { AbstractControl, FormArray, FormControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CreateQuizRequest, QuizOptionResponse, QuizResponse } from '../../models/quiz.model';

type QuestionControls = {
  content: FormControl<string>;
  options: FormArray<FormGroup<OptionControls>>;
};

type OptionControls = {
  content: FormControl<string>;
  isCorrect: FormControl<boolean>;
};

type TestFormControls = {
  title: FormControl<string>;
  description: FormControl<string>;
  questions: FormArray<FormGroup<QuestionControls>>;
};

const nonBlank: ValidatorFn = (control: AbstractControl): ValidationErrors | null =>
  typeof control.value === 'string' && control.value.trim().length > 0 ? null : { required: true };

const atLeastOneCorrectOption: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const options = control.get('options') as FormArray<FormGroup<OptionControls>> | null;
  return options?.controls.some((option) => option.controls.isCorrect.value)
    ? null
    : { noCorrectOption: true };
};

const atLeastOneQuestion: ValidatorFn = (control: AbstractControl): ValidationErrors | null =>
  control instanceof FormArray && control.length > 0 ? null : { noQuestions: true };

@Component({
  selector: 'app-qcm-test-form',
  standalone: false,
  templateUrl: './qcm-test-form.component.html',
  styleUrl: './qcm-test-form.component.css',
})
export class QcmTestFormComponent implements OnInit {
  @Input({ required: true }) skillTitle = '';
  @Input() mode: 'create' | 'edit' = 'create';
  @Input() test: QuizResponse | null = null;
  @Input() saving = false;
  @Input() error = '';
  @Output() cancelled = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<CreateQuizRequest>();
  @Output() formChanged = new EventEmitter<void>();

  private readonly destroyRef = inject(DestroyRef);
  readonly reviewAttempted = signal(false);
  readonly formReady = signal(false);
  readonly optionIndexes = [0, 1, 2, 3];

  readonly form = new FormGroup<TestFormControls>({
    title: new FormControl('', {
      nonNullable: true,
      validators: [nonBlank, Validators.maxLength(150)],
    }),
    description: new FormControl('', {
      nonNullable: true,
      validators: [Validators.maxLength(5000)],
    }),
    questions: new FormArray<FormGroup<QuestionControls>>([], atLeastOneQuestion),
  });

  constructor() {
    this.addQuestion();
    this.form.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.reviewAttempted.set(false);
        this.formReady.set(false);
        this.formChanged.emit();
      });
  }

  ngOnInit(): void {
    if (this.mode !== 'edit' || !this.test) return;

    this.form.controls.title.setValue(this.test.title, { emitEvent: false });
    this.form.controls.description.setValue(this.test.description ?? '', { emitEvent: false });
    this.questions.clear({ emitEvent: false });
    [...this.test.questions]
      .sort((first, second) => first.order - second.order)
      .forEach((question) => {
        const options = [...question.options].sort((first, second) => first.order - second.order);
        this.questions.push(this.createQuestion(question.content, options), { emitEvent: false });
      });
  }

  get questions(): FormArray<FormGroup<QuestionControls>> {
    return this.form.controls.questions;
  }

  addQuestion(): void {
    this.questions.push(this.createQuestion());
  }

  private createQuestion(content = '', existingOptions: QuizOptionResponse[] = []): FormGroup<QuestionControls> {
    const answerOptions = new FormArray<FormGroup<OptionControls>>(
      this.optionIndexes.map((_, index) => {
        const option = existingOptions[index];
        return new FormGroup<OptionControls>({
          content: new FormControl(option?.content ?? '', {
            nonNullable: true,
            validators: [nonBlank, Validators.maxLength(1000)],
          }),
          isCorrect: new FormControl(option?.isCorrect ?? false, { nonNullable: true }),
        });
      }),
    );

    return new FormGroup<QuestionControls>({
      content: new FormControl(content, {
        nonNullable: true,
        validators: [nonBlank, Validators.maxLength(5000)],
      }),
      options: answerOptions,
    }, { validators: atLeastOneCorrectOption });
  }

  removeQuestion(index: number): void {
    this.questions.removeAt(index);
  }

  submitForm(): void {
    if (this.saving) return;
    this.form.markAllAsTouched();
    this.reviewAttempted.set(true);
    this.formReady.set(this.form.valid);
    if (!this.form.valid) return;

    const value = this.form.getRawValue();
    this.submitted.emit({
      title: value.title.trim(),
      description: value.description.trim() || null,
      questions: value.questions.map((question, questionIndex) => ({
        content: question.content.trim(),
        order: questionIndex + 1,
        options: question.options.map((option, optionIndex) => ({
          content: option.content.trim(),
          order: optionIndex + 1,
          isCorrect: option.isCorrect,
        })),
      })),
    });
  }
}
