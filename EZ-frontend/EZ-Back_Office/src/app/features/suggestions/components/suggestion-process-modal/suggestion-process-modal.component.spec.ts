import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { SuggestionProcessModalComponent } from './suggestion-process-modal.component';

describe('SuggestionProcessModalComponent', () => {
  let component: SuggestionProcessModalComponent;
  let fixture: ComponentFixture<SuggestionProcessModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        SuggestionProcessModalComponent, 
        HttpClientTestingModule, 
        RouterTestingModule
      ]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(SuggestionProcessModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
