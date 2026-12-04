import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { buildRoadmapLayout, RoadmapLayout } from '../../models/roadmap-layout';
import { SkillPrerequisiteLink, SkillResponse } from '../../models/skill.model';

@Component({
  selector: 'app-skill-roadmap',
  standalone: false,
  templateUrl: './skill-roadmap.component.html',
  styleUrl: './skill-roadmap.component.css',
})
export class SkillRoadmapComponent implements OnChanges {
  @Input() skills: SkillResponse[] = [];
  @Input() links: SkillPrerequisiteLink[] = [];
  @Input() selectedSkillId: number | null = null;
  @Output() skillSelected = new EventEmitter<SkillResponse>();

  layout: RoadmapLayout = { nodes: [], edges: [], width: 0, height: 0 };
  hasCycle = false;

  ngOnChanges(_changes: SimpleChanges): void {
    this.layout = buildRoadmapLayout(this.skills, this.links);
    this.hasCycle = this.skills.length > 0 && this.layout.nodes.length === 0;
  }

  trackNode(_index: number, node: RoadmapLayout['nodes'][number]): number {
    return node.skill.id;
  }

  trackEdge(_index: number, edge: RoadmapLayout['edges'][number]): string {
    return edge.id;
  }

  onNodeKeydown(event: KeyboardEvent, skill: SkillResponse): void {
    if (event.key !== 'Enter' && event.key !== ' ') return;
    event.preventDefault();
    this.skillSelected.emit(skill);
  }
}
