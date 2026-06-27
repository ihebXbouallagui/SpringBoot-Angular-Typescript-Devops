import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { SuggestionModalComponent } from './suggestion-modal.component';

describe('SuggestionModalComponent', () => {
  let component: SuggestionModalComponent;
  let fixture: ComponentFixture<SuggestionModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        SuggestionModalComponent, 
        HttpClientTestingModule, 
        RouterTestingModule
      ]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(SuggestionModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
