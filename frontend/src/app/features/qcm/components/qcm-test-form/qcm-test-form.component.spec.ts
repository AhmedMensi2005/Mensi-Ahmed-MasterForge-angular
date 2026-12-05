import { CommonModule } from '@angular/common';
import { FormArray, ReactiveFormsModule } from '@angular/forms';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { QcmTestFormComponent } from './qcm-test-form.component';
import { CreateQuizRequest, QuizResponse } from '../../models/quiz.model';

describe('QcmTestFormComponent', () => {
  let fixture: ComponentFixture<QcmTestFormComponent>;
  let component: QcmTestFormComponent;

  const setQuestionContent = (questionIndex: number, content: string): void => {
    fixture.componentInstance.questions.at(questionIndex).get('content')?.setValue(content);
  };

  const setOptions = (questionIndex: number, correctOptionIndexes: number[] = [0]): void => {
    const options = fixture.componentInstance.questions.at(questionIndex).get('options') as FormArray;
    options.controls.forEach((option, optionIndex) => {
      option.get('content')?.setValue(` Option ${optionIndex + 1} `);
      option.get('isCorrect')?.setValue(correctOptionIndexes.includes(optionIndex));
    });
  };

  const makeValidForm = (): void => {
    component.form.controls.title.setValue(' Java fundamentals ');
    component.form.controls.description.setValue(' Intro test ');
    setQuestionContent(0, ' Which values are primitive? ');
    setOptions(0, [0, 2]);
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [QcmTestFormComponent],
      imports: [CommonModule, ReactiveFormsModule],
    }).compileComponents();
    fixture = TestBed.createComponent(QcmTestFormComponent);
    fixture.componentRef.setInput('skillTitle', 'Java');
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('starts with one question and exactly four answer options', () => {
    expect(component.questions.length).toBe(1);
    expect((component.questions.at(0).get('options') as FormArray).length).toBe(4);
    expect(fixture.nativeElement.querySelectorAll('input[type="checkbox"]').length).toBe(4);
  });

  it('adds and removes questions without changing the four-option structure', () => {
    component.addQuestion();
    expect(component.questions.length).toBe(2);
    expect((component.questions.at(1).get('options') as FormArray).length).toBe(4);

    component.removeQuestion(0);
    expect(component.questions.length).toBe(1);
    expect((component.questions.at(0).get('options') as FormArray).length).toBe(4);
  });

  it('rejects a test with no questions', () => {
    component.removeQuestion(0);
    const submitted = vi.fn();
    component.submitted.subscribe(submitted);

    component.submitForm();

    expect(component.questions.hasError('noQuestions')).toBe(true);
    expect(submitted).not.toHaveBeenCalled();
  });

  it('requires nonblank option text and at least one correct option', () => {
    component.form.controls.title.setValue('Java');
    setQuestionContent(0, 'Select an answer');
    const options = component.questions.at(0).get('options') as FormArray;
    options.controls.forEach((option) => option.get('content')?.setValue('Option'));

    expect(component.form.valid).toBe(false);
    options.at(0).get('content')?.setValue('   ');
    options.at(0).get('isCorrect')?.setValue(true);
    expect(options.at(0).get('content')?.hasError('required')).toBe(true);
    expect(component.questions.at(0).hasError('noCorrectOption')).toBe(false);

    options.at(0).get('content')?.setValue('Option 1');
    options.controls.forEach((option) => option.get('isCorrect')?.setValue(false));
    expect(component.questions.at(0).hasError('noCorrectOption')).toBe(true);
  });

  it('allows multiple correct options and submits trimmed values with stable ordering', () => {
    makeValidForm();
    const submitted = vi.fn();
    component.submitted.subscribe(submitted);

    component.submitForm();

    expect(submitted).toHaveBeenCalledOnce();
    const request = submitted.mock.calls[0][0] as CreateQuizRequest;
    expect(request.title).toBe('Java fundamentals');
    expect(request.description).toBe('Intro test');
    expect(request.questions[0]).toEqual({
      content: 'Which values are primitive?',
      order: 1,
      options: [
        { content: 'Option 1', order: 1, isCorrect: true },
        { content: 'Option 2', order: 2, isCorrect: false },
        { content: 'Option 3', order: 3, isCorrect: true },
        { content: 'Option 4', order: 4, isCorrect: false },
      ],
    });
  });

  it('prepopulates edits in question and option order, including the answer key', () => {
    const test: QuizResponse = {
      id: 42,
      skillId: 12,
      title: 'Java basics',
      description: null,
      questions: [{
        id: 81,
        content: 'Question one',
        order: 1,
        options: [
          { id: 101, content: 'Second', order: 2, isCorrect: true },
          { id: 102, content: 'First', order: 1, isCorrect: false },
          { id: 103, content: 'Fourth', order: 4, isCorrect: false },
          { id: 104, content: 'Third', order: 3, isCorrect: true },
        ],
      }],
      createdAt: '2026-12-05T10:30:00Z',
      updatedAt: '2026-12-05T10:30:00Z',
    };
    fixture.destroy();
    fixture = TestBed.createComponent(QcmTestFormComponent);
    fixture.componentRef.setInput('skillTitle', 'Java');
    fixture.componentRef.setInput('mode', 'edit');
    fixture.componentRef.setInput('test', test);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const options = component.questions.at(0).get('options') as FormArray;
    expect(component.form.controls.title.value).toBe('Java basics');
    expect(options.controls.map((option) => option.get('content')?.value)).toEqual(['First', 'Second', 'Third', 'Fourth']);
    expect(options.controls.map((option) => option.get('isCorrect')?.value)).toEqual([false, true, true, false]);

    component.form.controls.title.setValue('Java basics revised');
    const submitted = vi.fn();
    component.submitted.subscribe(submitted);
    component.submitForm();

    expect(submitted).toHaveBeenCalledOnce();
    expect((submitted.mock.calls[0][0] as CreateQuizRequest).title).toBe('Java basics revised');
  });

  it('does not emit while the form is saving', () => {
    makeValidForm();
    fixture.componentRef.setInput('saving', true);
    const submitted = vi.fn();
    component.submitted.subscribe(submitted);

    component.submitForm();

    expect(submitted).not.toHaveBeenCalled();
  });
});
