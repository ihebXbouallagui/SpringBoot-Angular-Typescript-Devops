import { describe, it, expect, beforeEach, vi } from 'vitest';
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { TrainingPackListComponent } from './training-pack-list.component';
import { TrainingPackService, TrainingPackModel } from '../core/services/training-pack';
import { PackContenuService, PackContenuModel } from '../core/services/pack-contenu';
import { ChangeDetectorRef } from '@angular/core';

describe('TrainingPackListComponent', () => {
  let component: TrainingPackListComponent;
  let fixture: ComponentFixture<TrainingPackListComponent>;
  let mockTrainingPackService: any;
  let mockPackContenuService: any;
  let mockRouter: any;
  let mockCdr: any;

  const mockTrainingPacks: TrainingPackModel[] = [
    {
      idTrainingPack: 1,
      titlePack: 'Java Fundamentals',
      descriptionPack: 'Learn Java basics',
      createdDateP: '2026-04-15T10:00:00'
    },
    {
      idTrainingPack: 2,
      titlePack: 'Spring Boot',
      descriptionPack: 'Learn Spring Boot',
      createdDateP: '2026-04-15T11:00:00'
    }
  ];

  const mockContents: PackContenuModel[] = [
    {
      idContentPack: 1,
      idTrainingPack: 1,
      titleContent: 'Introduction to Java',
      descriptionContent: 'Basic Java concepts'
    },
    {
      idContentPack: 2,
      idTrainingPack: 1,
      titleContent: 'Java OOP',
      descriptionContent: 'Object-oriented programming'
    }
  ];

  beforeEach(async () => {
    mockTrainingPackService = {
      getAll: vi.fn(),
      delete: vi.fn(),
      invalidateCache: vi.fn()
    };
    mockPackContenuService = {
      getByTrainingPackId: vi.fn(),
      delete: vi.fn()
    };
    mockRouter = {
      navigate: vi.fn()
    };
    mockCdr = {
      detectChanges: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [TrainingPackListComponent],
      providers: [
        { provide: TrainingPackService, useValue: mockTrainingPackService },
        { provide: PackContenuService, useValue: mockPackContenuService },
        { provide: Router, useValue: mockRouter },
        { provide: ChangeDetectorRef, useValue: mockCdr }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TrainingPackListComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('ngOnInit', () => {
    it('should load training packs on init', fakeAsync(() => {
      mockTrainingPackService.getAll.mockReturnValue(of(mockTrainingPacks));

      component.ngOnInit();
      tick(200);

      expect(component.loading).toBe(false);
      expect(component.trainingPacks.length).toBe(2);
      expect(component.error).toBeNull();
    }));
  });

  describe('load', () => {
    it('should load training packs successfully', fakeAsync(() => {
      mockTrainingPackService.getAll.mockReturnValue(of(mockTrainingPacks));

      component.load();
      tick(6100);

      expect(component.loading).toBe(false);
      expect(component.trainingPacks.length).toBe(2);
      expect(component.trainingPacks[0].titlePack).toBe('Java Fundamentals');
      expect(component.error).toBeNull();
    }));

    it('should handle empty response', fakeAsync(() => {
      mockTrainingPackService.getAll.mockReturnValue(of([]));

      component.load();
      tick(6100);

      expect(component.loading).toBe(false);
      expect(component.trainingPacks.length).toBe(0);
      expect(component.error).toBeNull();
    }));

    it('should set loading to true when starting to load', () => {
      mockTrainingPackService.getAll.mockReturnValue(of(mockTrainingPacks));

      component.load();

      expect(component.loading).toBe(true);
      expect(component.error).toBeNull();
    });
  });

  describe('toggleContents', () => {
    beforeEach(() => {
      component.trainingPacks = mockTrainingPacks.map(pack => ({
        ...pack,
        contents: [],
        showContents: false
      }));
    });

    it('should toggle showContents flag', () => {
      const pack = component.trainingPacks[0];
      expect(pack.showContents).toBe(false);

      component.toggleContents(pack);
      expect(pack.showContents).toBe(true);

      component.toggleContents(pack);
      expect(pack.showContents).toBe(false);
    });

    it('should load contents when expanding for the first time', () => {
      mockPackContenuService.getByTrainingPackId.mockReturnValue(of(mockContents));
      const pack = component.trainingPacks[0];

      component.toggleContents(pack);

      expect(mockPackContenuService.getByTrainingPackId).toHaveBeenCalledWith(1);
      expect(pack.contents?.length).toBe(2);
    });

    it('should not reload contents when collapsing', () => {
      const pack = component.trainingPacks[0];
      pack.contents = mockContents;
      pack.showContents = true;

      component.toggleContents(pack);

      expect(mockPackContenuService.getByTrainingPackId).not.toHaveBeenCalled();
      expect(pack.showContents).toBe(false);
    });
  });

  describe('create', () => {
    it('should navigate to new training pack form', () => {
      component.create();

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/training-packs/new']);
    });
  });

  describe('edit', () => {
    it('should navigate to edit form with pack id', () => {
      component.edit(1);

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/training-packs', 1, 'edit']);
    });

    it('should not navigate if id is undefined', () => {
      component.edit(undefined);

      expect(mockRouter.navigate).not.toHaveBeenCalled();
    });
  });

  describe('delete', () => {
    beforeEach(() => {
      vi.spyOn(window, 'confirm').mockReturnValue(true);
      mockTrainingPackService.getAll.mockReturnValue(of(mockTrainingPacks));
    });

    it('should delete training pack and reload list', fakeAsync(() => {
      mockTrainingPackService.delete.mockReturnValue(of(void 0));

      component.delete(1);
      tick(6100);

      expect(mockTrainingPackService.delete).toHaveBeenCalledWith(1);
      expect(mockTrainingPackService.invalidateCache).toHaveBeenCalled();
      expect(mockTrainingPackService.getAll).toHaveBeenCalled();
    }));

    it('should not delete if user cancels confirmation', () => {
      vi.mocked(window.confirm).mockReturnValue(false);

      component.delete(1);

      expect(mockTrainingPackService.delete).not.toHaveBeenCalled();
    });

    it('should not delete if id is undefined', () => {
      component.delete(undefined);

      expect(mockTrainingPackService.delete).not.toHaveBeenCalled();
    });
  });

  describe('deleteContent', () => {
    beforeEach(() => {
      vi.spyOn(window, 'confirm').mockReturnValue(true);
      component.trainingPacks = mockTrainingPacks.map(pack => ({
        ...pack,
        contents: pack.idTrainingPack === 1 ? mockContents : [],
        showContents: false
      }));
    });

    it('should delete content and update pack contents', () => {
      mockPackContenuService.delete.mockReturnValue(of(void 0));
      const pack = component.trainingPacks[0];

      component.deleteContent(1, 1);

      expect(mockPackContenuService.delete).toHaveBeenCalledWith(1);
      expect(pack.contents?.length).toBe(1);
      expect(pack.contents?.[0].idContentPack).toBe(2);
    });

    it('should not delete if user cancels confirmation', () => {
      vi.mocked(window.confirm).mockReturnValue(false);

      component.deleteContent(1, 1);

      expect(mockPackContenuService.delete).not.toHaveBeenCalled();
    });

    it('should not delete if content id is undefined', () => {
      component.deleteContent(1, undefined);

      expect(mockPackContenuService.delete).not.toHaveBeenCalled();
    });
  });

  describe('ngOnDestroy', () => {
    it('should unsubscribe from load subscription', () => {
      mockTrainingPackService.getAll.mockReturnValue(of(mockTrainingPacks));
      component.load();

      const loadSub = (component as any).loadSub;
      const unsubscribeSpy = vi.spyOn(loadSub, 'unsubscribe');

      component.ngOnDestroy();

      expect(unsubscribeSpy).toHaveBeenCalled();
    });
  });
});
