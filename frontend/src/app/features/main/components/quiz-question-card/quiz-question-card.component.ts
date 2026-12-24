import { Component, EventEmitter, Input, Output } from '@angular/core';
import { LearnerQuizOptionResponse, LearnerQuizQuestionResponse } from '../../models/learner-quiz.model';

@Component({
  selector: 'app-quiz-question-card',
  standalone: false,
  templateUrl: './quiz-question-card.component.html',
  styleUrl: './quiz-question-card.component.css',
})
export class QuizQuestionCardComponent {
  @Input({ required: true }) question!: LearnerQuizQuestionResponse;
  @Input() selectedOptionIds: readonly number[] = [];
  @Input() disabled = false;
  @Output() optionToggled = new EventEmitter<number>();

  isSelected(optionId: number): boolean {
    return this.selectedOptionIds.includes(optionId);
  }

  toggle(optionId: number): void {
    if (!this.disabled) this.optionToggled.emit(optionId);
  }

  trackOption(_index: number, option: LearnerQuizOptionResponse): number {
    return option.id;
  }

  optionLabel(order: number): string {
    return String.fromCharCode(64 + order);
  }
}
