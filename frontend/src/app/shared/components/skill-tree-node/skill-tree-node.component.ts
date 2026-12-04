import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-skill-tree-node',
  standalone: false,
  templateUrl: './skill-tree-node.component.html',
  styleUrl: './skill-tree-node.component.css',
})
export class SkillTreeNodeComponent {
  @Input() title = 'TypeScript';
  @Input() step = '02';
  @Input() kind: 'skill' | 'badge' = 'skill';
  @Input() status: 'locked' | 'available' | 'in-progress' | 'completed' = 'available';
  @Output() selected = new EventEmitter<string>();
}
