import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { HackathonsComponent } from './hackathons.component';

describe('HackathonsComponent', () => {
  let component: HackathonsComponent;
  let fixture: ComponentFixture<HackathonsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        HackathonsComponent, 
        HttpClientTestingModule, 
        RouterTestingModule
      ]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(HackathonsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
