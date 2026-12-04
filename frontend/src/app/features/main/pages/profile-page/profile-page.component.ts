import { Component, inject } from '@angular/core';
import { AuthService } from '../../../../core/services/auth.service';

interface ProfileStatistic {
  label: string;
  value: string;
  detail: string;
}

@Component({
  selector: 'app-profile-page',
  standalone: false,
  templateUrl: './profile-page.component.html',
  styleUrl: './profile-page.component.css',
})
export class ProfilePageComponent {
  readonly auth = inject(AuthService);
  readonly statistics: ProfileStatistic[] = [
    { label: 'SKILLS IN PROGRESS', value: '02', detail: 'Keep building your momentum' },
    { label: 'SKILLS COMPLETED', value: '01', detail: 'Your progress, one step at a time' },
    { label: 'CLASSES JOINED', value: '02', detail: 'Learning with your community' },
  ];
}
