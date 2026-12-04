import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AchievementBadgeComponent } from './components/achievement-badge/achievement-badge.component';
import { ProgressBarComponent } from './components/progress-bar/progress-bar.component';
import { SkillCardComponent } from './components/skill-card/skill-card.component';
import { SkillTreeNodeComponent } from './components/skill-tree-node/skill-tree-node.component';
import { StatTileComponent } from './components/stat-tile/stat-tile.component';

@NgModule({
  declarations: [
    AchievementBadgeComponent,
    ProgressBarComponent,
    SkillCardComponent,
    SkillTreeNodeComponent,
    StatTileComponent,
  ],
  imports: [CommonModule],
  exports: [
    AchievementBadgeComponent,
    ProgressBarComponent,
    SkillCardComponent,
    SkillTreeNodeComponent,
    StatTileComponent,
  ],
})
export class SharedModule {}
