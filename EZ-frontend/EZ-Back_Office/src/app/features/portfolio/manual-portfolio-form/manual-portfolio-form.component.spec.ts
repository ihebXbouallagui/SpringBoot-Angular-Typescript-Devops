import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ManualPortfolioFormComponent } from './manual-portfolio-form.component';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { AdminPortfolioService } from '../services/admin-portfolio.service';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { Visibility, CertificateStatus } from '../models/portfolio.models';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';

describe('ManualPortfolioFormComponent', () => {
  let component: ManualPortfolioFormComponent;
  let fixture: ComponentFixture<ManualPortfolioFormComponent>;
  let adminServiceSpy: jasmine.SpyObj<AdminPortfolioService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    adminServiceSpy = jasmine.createSpyObj('AdminPortfolioService', ['manualCreate']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [ManualPortfolioFormComponent, ReactiveFormsModule, HttpClientTestingModule, RouterTestingModule],
      providers: [
        { provide: AdminPortfolioService, useValue: adminServiceSpy },
        { provide: Router, useValue: routerSpy },
        FormBuilder
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ManualPortfolioFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have invalid form when empty', () => {
    expect(component.form.valid).toBeFalse();
  });

  it('should validate learnerId and learnerName', () => {
    const id = component.form.get('learnerId');
    const name = component.form.get('learnerName');

    id?.setValue(0);
    expect(id?.hasError('min')).toBeTrue();

    name?.setValue('A');
    expect(name?.hasError('minlength')).toBeTrue();
  });

  it('should disable featured when visibility is PRIVATE', () => {
    const visibility = component.form.get('visibility');
    const featured = component.form.get('featured');

    visibility?.setValue(Visibility.PRIVATE);
    expect(featured?.disabled).toBeTrue();
    expect(featured?.value).toBeFalse();

    visibility?.setValue(Visibility.PUBLIC);
    expect(featured?.enabled).toBeTrue();
  });

  it('should call manualCreate on valid submit', () => {
    component.form.patchValue({
      learnerId: 100,
      learnerName: 'John Doe',
      certificateId: 1,
      certificateTitle: 'Java Master',
      courseTitle: 'Spring Boot',
      issueDate: '2024-01-01',
      certificateStatus: CertificateStatus.VALID,
      visibility: Visibility.PUBLIC,
      featured: true
    });
    adminServiceSpy.manualCreate.and.returnValue(of({} as any));

    component.onSubmit();

    expect(adminServiceSpy.manualCreate).toHaveBeenCalled();
    expect(component.success).toBeTrue();
  });

  it('should handle backend validation errors', () => {
    component.form.patchValue({
      learnerId: 100,
      learnerName: 'John Doe',
      certificateId: 1,
      certificateTitle: 'Java Master',
      courseTitle: 'Spring Boot',
      issueDate: '2024-01-01',
      certificateStatus: CertificateStatus.VALID,
      visibility: Visibility.PUBLIC,
      featured: true
    });
    const errorResponse = { error: { message: 'Duplicate entry' } };
    adminServiceSpy.manualCreate.and.returnValue(throwError(() => errorResponse));

    component.onSubmit();

    expect(component.error).toBe('Duplicate entry');
    expect(component.loading).toBeFalse();
  });
});
