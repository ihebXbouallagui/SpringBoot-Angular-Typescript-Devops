import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddDefiModalComponent } from './add-defi-modal.component';

describe('AddDefiModalComponent', () => {
  let component: AddDefiModalComponent;
  let fixture: ComponentFixture<AddDefiModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddDefiModalComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AddDefiModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
