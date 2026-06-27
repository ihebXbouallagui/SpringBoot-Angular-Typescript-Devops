import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PortfolioDetailsComponent } from './portfolio-details.component';
import { PortfolioService } from '../services/portfolio.service';
import { LearnerToolsService } from '../services/learner-tools.service';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { FormsModule } from '@angular/forms';
import { Visibility } from '../models/portfolio.models';

describe('PortfolioDetailsComponent', () => {
  let component: PortfolioDetailsComponent;
  let fixture: ComponentFixture<PortfolioDetailsComponent>;
  let portfolioServiceSpy: jasmine.SpyObj<PortfolioService>;
  let learnerToolsServiceSpy: jasmine.SpyObj<LearnerToolsService>;

  const mockDetails = {
    id: 1,
    certificateTitle: 'Java Master',
    courseTitle: 'Spring Boot',
    visibility: Visibility.PUBLIC,
    featured: false,
    shareEnabled: false
  };

  beforeEach(async () => {
    portfolioServiceSpy = jasmine.createSpyObj('PortfolioService', ['getCertificateDetails', 'getCurrentLearnerId', 'generateShareLink']);
    learnerToolsServiceSpy = jasmine.createSpyObj('LearnerToolsService', ['getNotes', 'getRating', 'addNote', 'saveOrUpdateRating']);

    await TestBed.configureTestingModule({
      imports: [PortfolioDetailsComponent, HttpClientTestingModule, RouterTestingModule, FormsModule],
      providers: [
        { provide: PortfolioService, useValue: portfolioServiceSpy },
        { provide: LearnerToolsService, useValue: learnerToolsServiceSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: { paramMap: { get: () => '1' } }
          }
        }
      ]
    }).compileComponents();

    portfolioServiceSpy.getCurrentLearnerId.and.returnValue(100);
    portfolioServiceSpy.getCertificateDetails.and.returnValue(of(mockDetails as any));
    learnerToolsServiceSpy.getNotes.and.returnValue(of([]));
    learnerToolsServiceSpy.getRating.and.returnValue(of(null));

    fixture = TestBed.createComponent(PortfolioDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load details and tools on init', () => {
    expect(portfolioServiceSpy.getCertificateDetails).toHaveBeenCalledWith(1, 100);
    expect(learnerToolsServiceSpy.getNotes).toHaveBeenCalled();
    expect(learnerToolsServiceSpy.getRating).toHaveBeenCalled();
  });

  it('should call addNote and optimistic update', () => {
    const newNote = { id: 99, content: 'Great cert!' };
    learnerToolsServiceSpy.addNote.and.returnValue(of(newNote as any));
    component.newNoteContent = 'Great cert!';
    
    component.addNote();

    expect(learnerToolsServiceSpy.addNote).toHaveBeenCalledWith(100, 1, { content: 'Great cert!' });
    expect(component.notes.length).toBe(1);
    expect(component.newNoteContent).toBe('');
  });

  it('should call saveOrUpdateRating when rating is selected', () => {
    const newRating = { id: 1, ratingValue: 4 };
    learnerToolsServiceSpy.saveOrUpdateRating.and.returnValue(of(newRating as any));

    component.rateCertificate(4);

    expect(learnerToolsServiceSpy.saveOrUpdateRating).toHaveBeenCalledWith(100, 1, { ratingValue: 4 });
    expect(component.rating?.ratingValue).toBe(4);
  });
});
