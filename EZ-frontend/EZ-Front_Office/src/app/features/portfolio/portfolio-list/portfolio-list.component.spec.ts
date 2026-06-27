import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { PortfolioListComponent } from './portfolio-list.component';
import { PortfolioService } from '../services/portfolio.service';
import { LearnerToolsService } from '../services/learner-tools.service';
import { of, throwError } from 'rxjs';
import { Visibility } from '../models/portfolio.models';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { FormsModule } from '@angular/forms';

describe('PortfolioListComponent', () => {
  let component: PortfolioListComponent;
  let fixture: ComponentFixture<PortfolioListComponent>;
  let portfolioServiceSpy: jasmine.SpyObj<PortfolioService>;
  let learnerToolsServiceSpy: jasmine.SpyObj<LearnerToolsService>;

  const mockCerts = [
    { id: 1, certificateTitle: 'Java', courseTitle: 'Spring', visibility: Visibility.PUBLIC, featured: false, archived: false, certificateStatus: 'VALID' },
    { id: 2, certificateTitle: 'Angular', courseTitle: 'Typescript', visibility: Visibility.PRIVATE, featured: false, archived: false, certificateStatus: 'VALID' }
  ];

  beforeEach(async () => {
    portfolioServiceSpy = jasmine.createSpyObj('PortfolioService', ['getLearnerCertificates', 'getCurrentLearnerId', 'updateVisibility']);
    learnerToolsServiceSpy = jasmine.createSpyObj('LearnerToolsService', ['getTodos']);

    await TestBed.configureTestingModule({
      imports: [PortfolioListComponent, HttpClientTestingModule, RouterTestingModule, FormsModule],
      providers: [
        { provide: PortfolioService, useValue: portfolioServiceSpy },
        { provide: LearnerToolsService, useValue: learnerToolsServiceSpy }
      ]
    }).compileComponents();

    portfolioServiceSpy.getCurrentLearnerId.and.returnValue(100);
    portfolioServiceSpy.getLearnerCertificates.and.returnValue(of(mockCerts as any));
    learnerToolsServiceSpy.getTodos.and.returnValue(of([]));

    fixture = TestBed.createComponent(PortfolioListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load certificates on init', () => {
    expect(portfolioServiceSpy.getLearnerCertificates).toHaveBeenCalledWith(100);
    expect(component.certificates.length).toBe(2);
  });

  it('should filter certificates by search term', () => {
    component.searchTerm = 'Java';
    expect(component.displayedCertificates.length).toBe(1);
    expect(component.displayedCertificates[0].certificateTitle).toBe('Java');
  });

  it('should filter by visibility', () => {
    component.visibilityFilter = 'PRIVATE';
    expect(component.displayedCertificates.length).toBe(1);
    expect(component.displayedCertificates[0].visibility).toBe(Visibility.PRIVATE);
  });

  it('should call updateVisibility when visibility is changed', () => {
    const updatedCert = { ...mockCerts[0], visibility: Visibility.PRIVATE };
    portfolioServiceSpy.updateVisibility.and.returnValue(of(updatedCert as any));

    component.setVisibility(mockCerts[0] as any, Visibility.PRIVATE);

    expect(portfolioServiceSpy.updateVisibility).toHaveBeenCalledWith(mockCerts[0].id, 100, { visibility: Visibility.PRIVATE });
  });

  it('should handle errors when loading certificates', () => {
    portfolioServiceSpy.getLearnerCertificates.and.returnValue(throwError(() => new Error('Server error')));
    component.loadCertificates();
    expect(component.error).toBe('Erreur lors du chargement du portfolio.');
    expect(component.loading).toBeFalse();
  });
});
