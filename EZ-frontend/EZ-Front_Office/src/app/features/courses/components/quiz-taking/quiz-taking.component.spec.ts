import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { QuizTakingComponent } from './quiz-taking.component';

describe('QuizTakingComponent', () => {
  let component: QuizTakingComponent;
  let fixture: ComponentFixture<QuizTakingComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        QuizTakingComponent, 
        HttpClientTestingModule, 
        RouterTestingModule
      ]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(QuizTakingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
