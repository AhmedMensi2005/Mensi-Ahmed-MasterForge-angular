import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { SuggestionsPageComponent } from './pages/suggestions-page/suggestions-page.component';

@NgModule({
  declarations: [SuggestionsPageComponent],
  imports: [
    CommonModule,
    SharedModule,
    RouterModule.forChild([
      { path: '', component: SuggestionsPageComponent },
    ]),
  ],
})
export class SuggestionsModule {}
