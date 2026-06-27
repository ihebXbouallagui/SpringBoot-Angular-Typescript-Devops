import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { LearnerToolsService } from './learner-tools.service';
import { TodoPriority, TodoStatus } from '../models/learner-tools.models';

describe('LearnerToolsService', () => {
  let service: LearnerToolsService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [LearnerToolsService]
    });
    service = TestBed.inject(LearnerToolsService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch notes', () => {
    const dummyNotes = [{ id: 1, content: 'Test Note' }];
    service.getNotes(100, 1).subscribe(notes => {
      expect(notes.length).toBe(1);
      expect(notes[0].content).toBe('Test Note');
    });

    const req = httpMock.expectOne('http://localhost:8086/api/portfolio/learner/100/tools/notes/1');
    expect(req.request.method).toBe('GET');
    req.flush(dummyNotes);
  });

  it('should add a todo', () => {
    const dummyTodo = { id: 1, title: 'New Todo' };
    const createDto = { title: 'New Todo', priority: TodoPriority.HIGH, status: TodoStatus.PENDING };

    service.addTodo(100, createDto).subscribe(todo => {
      expect(todo.title).toBe('New Todo');
    });

    const req = httpMock.expectOne('http://localhost:8086/api/portfolio/learner/100/tools/todos');
    expect(req.request.method).toBe('POST');
    req.flush(dummyTodo);
  });

  it('should update a rating', () => {
    const dummyRating = { id: 1, ratingValue: 5 };
    const updateDto = { ratingValue: 5 };

    service.saveOrUpdateRating(100, 1, updateDto).subscribe(rating => {
      expect(rating.ratingValue).toBe(5);
    });

    const req = httpMock.expectOne('http://localhost:8086/api/portfolio/learner/100/tools/ratings/1');
    expect(req.request.method).toBe('PUT');
    req.flush(dummyRating);
  });
});
