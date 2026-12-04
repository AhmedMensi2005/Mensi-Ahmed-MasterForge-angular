import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { GeneralMasterPageComponent } from './pages/general-master-page/general-master-page.component';
import { ClassesPageComponent } from './pages/classes-page/classes-page.component';
import { ProfilePageComponent } from './pages/profile-page/profile-page.component';

@NgModule({
  declarations: [
    GeneralMasterPageComponent,
    ClassesPageComponent,
    ProfilePageComponent,
  ],
  imports: [
    CommonModule,
    SharedModule,
    RouterModule.forChild([
      { path: '', pathMatch: 'full', redirectTo: 'master' },
      { path: 'master', component: GeneralMasterPageComponent },
      { path: 'classes', component: ClassesPageComponent },
      { path: 'profile', component: ProfilePageComponent },
      { path: '**', redirectTo: 'master' },
    ]),
  ],
})
export class MainModule {}
