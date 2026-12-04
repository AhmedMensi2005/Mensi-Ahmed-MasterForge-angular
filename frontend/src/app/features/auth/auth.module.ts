import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthPageComponent } from './pages/auth-page/auth-page.component';

@NgModule({
  declarations: [AuthPageComponent],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule.forChild([
      { path: 'login', component: AuthPageComponent, data: { mode: 'login' } },
      { path: 'register', component: AuthPageComponent, data: { mode: 'register' } },
      { path: '', pathMatch: 'full', redirectTo: 'login' },
    ]),
  ],
})
export class AuthModule {}
