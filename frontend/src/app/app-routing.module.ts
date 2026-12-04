import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'suggestions',
    loadChildren: () => import('./features/main/suggestions.module')
      .then((module) => module.SuggestionsModule),
  },
  {
    path: 'main',
    loadChildren: () => import('./features/main/main.module')
      .then((module) => module.MainModule),
  },
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth.module')
      .then((module) => module.AuthModule),
  },
  { path: '', pathMatch: 'full', redirectTo: 'main' },
  { path: '**', redirectTo: 'main' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
