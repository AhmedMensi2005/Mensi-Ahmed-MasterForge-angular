import { Component } from '@angular/core';

interface JoinedClass {
  code: string;
  name: string;
  teacher: string;
  learners: number;
  progress: number;
}

@Component({
  selector: 'app-classes-page',
  standalone: false,
  templateUrl: './classes-page.component.html',
  styleUrl: './classes-page.component.css',
})
export class ClassesPageComponent {
  readonly classes: JoinedClass[] = [
    { code: 'CLS / 01', name: 'Web Foundations', teacher: 'Instructor · Samira Ben Ali', learners: 18, progress: 64 },
    { code: 'CLS / 02', name: 'Design Thinking', teacher: 'Instructor · Youssef Trabelsi', learners: 24, progress: 32 },
  ];
}
