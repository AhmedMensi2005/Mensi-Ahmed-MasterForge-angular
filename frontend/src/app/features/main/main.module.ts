import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared.module';
import { GeneralMasterPageComponent } from './pages/general-master-page/general-master-page.component';
import { ClassesPageComponent } from './pages/classes-page/classes-page.component';
import { ProfilePageComponent } from './pages/profile-page/profile-page.component';
import { MyClassPageComponent } from './pages/my-class-page/my-class-page.component';
import { SkillTreeListComponent } from './components/skill-tree-list/skill-tree-list.component';
import { SkillTreeFormComponent } from './components/skill-tree-form/skill-tree-form.component';
import { SkillTreeWorkspacePageComponent } from './pages/skill-tree-workspace-page/skill-tree-workspace-page.component';
import { SkillRoadmapComponent } from './components/skill-roadmap/skill-roadmap.component';
import { SkillFormComponent } from './components/skill-form/skill-form.component';
import { QcmTestListComponent } from '../qcm/components/qcm-test-list/qcm-test-list.component';
import { QcmTestFormComponent } from '../qcm/components/qcm-test-form/qcm-test-form.component';

@NgModule({
  declarations: [
    GeneralMasterPageComponent,
    ClassesPageComponent,
    ProfilePageComponent,
    MyClassPageComponent,
    SkillTreeListComponent,
    SkillTreeFormComponent,
    SkillTreeWorkspacePageComponent,
    SkillRoadmapComponent,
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
      { path: 'master', component: GeneralMasterPageComponent },
      { path: 'classes', component: ClassesPageComponent },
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
