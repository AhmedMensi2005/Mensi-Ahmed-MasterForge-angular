import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MasterTreeResponse } from '../../models/master-tree.model';

@Component({
  selector: 'app-skill-tree-list',
  standalone: false,
  templateUrl: './skill-tree-list.component.html',
  styleUrl: './skill-tree-list.component.css',
})
export class SkillTreeListComponent {
  @Input() trees: MasterTreeResponse[] = [];
  @Input() loading = false;
  @Input() error = '';

  @Output() retry = new EventEmitter<void>();
  @Output() editRequested = new EventEmitter<MasterTreeResponse>();
  @Output() deleteRequested = new EventEmitter<MasterTreeResponse>();

  trackById(_index: number, tree: MasterTreeResponse): number {
    return tree.id;
  }

  entryNumber(index: number): string {
    return String(index + 1).padStart(2, '0');
  }
}
