import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared.module';
import { GeneralMasterPageComponent } from './pages/general-master-page/general-master-page.component';
import { JoinedClassesPageComponent } from './pages/joined-classes-page/joined-classes-page.component';
import { JoinedClassDetailPageComponent } from './pages/joined-class-detail-page/joined-class-detail-page.component';
import { LearnerSkillTreePageComponent } from './pages/learner-skill-tree-page/learner-skill-tree-page.component';
import { LearnerQuizPageComponent } from './pages/learner-quiz-page/learner-quiz-page.component';
import { ProfilePageComponent } from './pages/profile-page/profile-page.component';
import { MyClassPageComponent } from './pages/my-class-page/my-class-page.component';
import { SkillTreeListComponent } from './components/skill-tree-list/skill-tree-list.component';
import { SkillTreeFormComponent } from './components/skill-tree-form/skill-tree-form.component';
import { SkillTreeWorkspacePageComponent } from './pages/skill-tree-workspace-page/skill-tree-workspace-page.component';
import { SkillRoadmapComponent } from './components/skill-roadmap/skill-roadmap.component';
import { QuizQuestionCardComponent } from './components/quiz-question-card/quiz-question-card.component';
import { PublicRoadmapCardComponent } from './components/public-roadmap-card/public-roadmap-card.component';
import { SkillFormComponent } from './components/skill-form/skill-form.component';
import { QcmTestListComponent } from '../qcm/components/qcm-test-list/qcm-test-list.component';
import { QcmTestFormComponent } from '../qcm/components/qcm-test-form/qcm-test-form.component';

@NgModule({
  declarations: [
    GeneralMasterPageComponent,
    JoinedClassesPageComponent,
    JoinedClassDetailPageComponent,
    LearnerSkillTreePageComponent,
    LearnerQuizPageComponent,
    ProfilePageComponent,
    MyClassPageComponent,
    SkillTreeListComponent,
    SkillTreeFormComponent,
    SkillTreeWorkspacePageComponent,
    SkillRoadmapComponent,
    QuizQuestionCardComponent,
    PublicRoadmapCardComponent,
    SkillFormComponent,
    QcmTestListComponent,
    QcmTestFormComponent,
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    SharedModule,
    RouterModule.forChild([
      { path: '', pathMatch: 'full', redirectTo: 'master' },
      { path: 'master/roadmaps/:masterTreeId/skills/:skillId/quiz', component: LearnerQuizPageComponent, data: { generalMaster: true } },
      { path: 'master/roadmaps/:masterTreeId', component: LearnerSkillTreePageComponent, data: { generalMaster: true } },
      { path: 'master', component: GeneralMasterPageComponent },
      { path: 'classes/:classId/skill-trees/:masterTreeId/skills/:skillId/quiz', component: LearnerQuizPageComponent },
      { path: 'classes/:classId/skill-trees/:masterTreeId', component: LearnerSkillTreePageComponent },
      { path: 'classes/:classId', component: JoinedClassDetailPageComponent },
      { path: 'classes', component: JoinedClassesPageComponent },
      {
        path: 'myclass',
        children: [
          { path: '', pathMatch: 'full', component: MyClassPageComponent },
          { path: 'skill-trees/:id/qcm/:skillId', component: SkillTreeWorkspacePageComponent },
          { path: 'skill-trees/:id', component: SkillTreeWorkspacePageComponent },
        ],
      },
      { path: 'profile', component: ProfilePageComponent },
      { path: '**', redirectTo: 'master' },
    ]),
  ],
})
export class MainModule {}
