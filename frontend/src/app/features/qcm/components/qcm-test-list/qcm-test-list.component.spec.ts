import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Observable, Subject, of, throwError } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { TestService } from '../../../../core/services/test.service';
import { QuizResponse } from '../../models/quiz.model';
import { QcmTestListComponent } from './qcm-test-list.component';

describe('QcmTestListComponent', () => {
  let fixture: ComponentFixture<QcmTestListComponent>;
  let component: QcmTestListComponent;
  let testService: {
    getBySkill: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
  };
  let api: { getErrorMessage: ReturnType<typeof vi.fn> };

  const quiz: QuizResponse = {
    id: 42,
    skillId: 12,
    title: 'Java basics',
    description: 'An introduction',
    questions: [{
      id: 81,
      content: 'Question one',
      order: 1,
      options: [
        { id: 101, content: 'One', order: 1, isCorrect: true },
        { id: 102, content: 'Two', order: 2, isCorrect: false },
        { id: 103, content: 'Three', order: 3, isCorrect: false },
        { id: 104, content: 'Four', order: 4, isCorrect: false },
      ],
    }],
    createdAt: '2026-12-05T10:30:00Z',
    updatedAt: '2026-12-05T10:30:00Z',
  };

  beforeEach(async () => {
    testService = {
      getBySkill: vi.fn().mockReturnValue(of([])),
      delete: vi.fn().mockReturnValue(of(undefined)),
    };
    api = { getErrorMessage: vi.fn((_error: unknown, fallback: string) => fallback) };

    await TestBed.configureTestingModule({
      declarations: [QcmTestListComponent],
      imports: [CommonModule],
      providers: [
        { provide: TestService, useValue: testService },
        { provide: ApiService, useValue: api },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(QcmTestListComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('skillId', 12);
  });

  it('shows loading, then displays the loaded test and its question count', () => {
    const pending = new Subject<QuizResponse[]>();
    testService.getBySkill.mockReturnValue(pending);
    fixture.detectChanges();
    expect(component.loading()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Loading QCM tests');

    pending.next([quiz]);
    pending.complete();
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(fixture.nativeElement.textContent).toContain('Java basics');
    expect(fixture.nativeElement.textContent).toContain('1 question');
  });

  it('shows an empty state with an action to create the first test', () => {
    fixture.detectChanges();
    const create = vi.fn();
    component.createRequested.subscribe(create);

    expect(fixture.nativeElement.textContent).toContain('No QCM test yet');
    (fixture.nativeElement.querySelector('.create-test') as HTMLButtonElement).click();
    expect(create).toHaveBeenCalledOnce();
  });

  it('displays retrieval errors and can retry', () => {
    const failure = new HttpErrorResponse({ status: 500 });
    testService.getBySkill.mockReturnValueOnce(throwError(() => failure)).mockReturnValueOnce(of([quiz]));
    fixture.detectChanges();
    fixture.detectChanges();

    expect(component.error()).toBe('Unable to load the QCM tests for this skill.');
    expect(fixture.nativeElement.textContent).toContain('Try again');
    component.loadTests();
    fixture.detectChanges();
    expect(component.tests()).toEqual([quiz]);
    expect(testService.getBySkill).toHaveBeenCalledTimes(2);
  });

  it('ignores a stale response after the selected skill changes', () => {
    const firstSkill = new Subject<QuizResponse[]>();
    const secondSkill = new Subject<QuizResponse[]>();
    testService.getBySkill.mockReturnValueOnce(firstSkill).mockReturnValueOnce(secondSkill);
    fixture.detectChanges();
    fixture.componentRef.setInput('skillId', 13);
    fixture.detectChanges();

    firstSkill.next([quiz]);
    expect(component.tests()).toEqual([]);
    secondSkill.next([]);
    expect(component.tests()).toEqual([]);
    expect(testService.getBySkill).toHaveBeenNthCalledWith(1, 12);
    expect(testService.getBySkill).toHaveBeenNthCalledWith(2, 13);
  });

  it('requests a refresh after deleting and emits the deleted title', () => {
    testService.getBySkill.mockReturnValueOnce(of([quiz])).mockReturnValueOnce(of([]));
    fixture.detectChanges();
    component.deleteTarget.set(quiz);
    Object.defineProperty(component, 'deleteDialog', {
      configurable: true,
      value: { nativeElement: { close: vi.fn() } },
    });
    const deleted = vi.fn();
    component.deleted.subscribe(deleted);

    component.confirmDelete();

    expect(testService.delete).toHaveBeenCalledWith(42);
    expect(testService.getBySkill).toHaveBeenCalledTimes(2);
    expect(component.tests()).toEqual([]);
    expect(deleted).toHaveBeenCalledWith('Java basics');
  });

  it('shows an API error when deletion fails', () => {
    const failure = new HttpErrorResponse({ status: 403 });
    api.getErrorMessage.mockReturnValue('Only the class owner can delete this test.');
    testService.delete.mockReturnValue(throwError(() => failure) as Observable<void>);
    component.deleteTarget.set(quiz);

    component.confirmDelete();

    expect(component.deleteError()).toBe('Only the class owner can delete this test.');
    expect(testService.getBySkill).toHaveBeenCalledTimes(0);
  });
});
