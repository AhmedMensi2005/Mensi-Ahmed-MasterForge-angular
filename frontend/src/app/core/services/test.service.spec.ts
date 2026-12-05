import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from './api.service';
import { TestService } from './test.service';
import { CreateQuizRequest, QuizResponse } from '../../features/qcm/models/quiz.model';

describe('TestService', () => {
  let service: TestService;
  let api: {
    get: ReturnType<typeof vi.fn>;
    post: ReturnType<typeof vi.fn>;
    put: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
  };

  const request: CreateQuizRequest = {
    title: 'Java basics',
    description: null,
    questions: [{
      content: 'Pick primitive types',
      order: 1,
      options: [
        { content: 'int', order: 1, isCorrect: true },
        { content: 'String', order: 2, isCorrect: false },
        { content: 'boolean', order: 3, isCorrect: true },
        { content: 'ArrayList', order: 4, isCorrect: false },
      ],
    }],
  };

  beforeEach(() => {
    api = {
      get: vi.fn().mockReturnValue(of([])),
      post: vi.fn().mockReturnValue(of({})),
      put: vi.fn().mockReturnValue(of({})),
      delete: vi.fn().mockReturnValue(of(undefined)),
    };
    TestBed.configureTestingModule({
      providers: [TestService, { provide: ApiService, useValue: api }],
    });
    service = TestBed.inject(TestService);
  });

  it('uses the management endpoints for listing and loading a test', () => {
    service.getBySkill(12).subscribe();
    service.getById(42).subscribe();

    expect(api.get).toHaveBeenNthCalledWith(1, '/skills/12/quizzes');
    expect(api.get).toHaveBeenNthCalledWith(2, '/quizzes/42');
  });

  it('sends the complete ordered payload when creating and replacing a test', () => {
    service.createForSkill(12, request).subscribe();
    service.update(42, request).subscribe();

    expect(api.post).toHaveBeenCalledWith('/skills/12/quizzes', request);
    expect(api.put).toHaveBeenCalledWith('/quizzes/42', request);
  });

  it('deletes a test by its ID', () => {
    service.delete(42).subscribe();

    expect(api.delete).toHaveBeenCalledWith('/quizzes/42');
  });

  it('keeps the API response typed as the owner-facing quiz shape', () => {
    const response = {
      id: 42,
      skillId: 12,
      title: 'Java basics',
      description: null,
      questions: [],
      createdAt: '2026-12-05T10:30:00Z',
      updatedAt: '2026-12-05T10:30:00Z',
    } satisfies QuizResponse;
    api.get.mockReturnValue(of(response));

    let actual: QuizResponse | undefined;
    service.getById(42).subscribe((value) => actual = value);

    expect(actual).toEqual(response);
  });
});
