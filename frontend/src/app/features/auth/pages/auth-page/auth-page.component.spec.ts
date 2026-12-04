import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterTestingModule } from '@angular/router/testing';
import { AuthPageComponent } from './auth-page.component';

describe('AuthPageComponent', () => {
  let fixture: ComponentFixture<AuthPageComponent>;
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [ReactiveFormsModule, RouterTestingModule], declarations: [AuthPageComponent] }).compileComponents();
    fixture = TestBed.createComponent(AuthPageComponent);
    fixture.detectChanges();
  });
  it('creates the sign-in page with required form controls', () => {
    expect(fixture.componentInstance).toBeTruthy();
    expect(fixture.componentInstance.form.controls.email).toBeTruthy();
  });
});
