import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SkillCardComponent } from './components/skill-card/skill-card.component';

@NgModule({
  declarations: [SkillCardComponent],
  imports: [CommonModule],
  exports: [SkillCardComponent],
})
export class SharedModule {}
