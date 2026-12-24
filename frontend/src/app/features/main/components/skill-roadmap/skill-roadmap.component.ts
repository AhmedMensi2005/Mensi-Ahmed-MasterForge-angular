import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { buildRoadmapLayout, RoadmapLayout } from '../../models/roadmap-layout';
import { SkillProgressStatus } from '../../models/learner-progress.model';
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
  @Input() skillStatuses: ReadonlyMap<number, SkillProgressStatus> = new Map();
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

  skillStatus(skillId: number): SkillProgressStatus | null {
    return this.skillStatuses.get(skillId) ?? null;
  }

  nodeTitle(skill: SkillResponse): string {
    const maximumLength = 24;
    return skill.title.length > maximumLength
      ? `${skill.title.slice(0, maximumLength - 1)}…`
      : skill.title;
  }

  nodePositionLabel(skill: SkillResponse): string {
    const status = this.skillStatus(skill.id);
    const position = skill.finalMasterSkill ? 'FINAL MASTERSKILL' : `SKILL / ${skill.position}`;
    return status ? `${position} · ${status}` : position;
  }

  nodeAriaLabel(skill: SkillResponse): string {
    const status = this.skillStatus(skill.id);
    const descriptor = skill.finalMasterSkill ? 'final MasterSkill' : skill.difficulty;
    return `${skill.title}, ${descriptor}${status ? `, ${status.toLowerCase()}` : ''}`;
  }

  onNodeKeydown(event: KeyboardEvent, skill: SkillResponse): void {
    if (event.key !== 'Enter' && event.key !== ' ') return;
    event.preventDefault();
    this.skillSelected.emit(skill);
  }
}
