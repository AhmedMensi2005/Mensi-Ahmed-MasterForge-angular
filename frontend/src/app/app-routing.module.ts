import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'learning',
    loadChildren: () => import('./features/learning/learning.module')
      .then((module) => module.LearningModule),
  },
  { path: '', pathMatch: 'full', redirectTo: 'learning' },
  { path: '**', redirectTo: 'learning' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
