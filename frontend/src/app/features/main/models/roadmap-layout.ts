import { SkillPrerequisiteLink, SkillResponse } from './skill.model';

export interface RoadmapNode {
  skill: SkillResponse;
  x: number;
  y: number;
  width: number;
  height: number;
}

export interface RoadmapEdge {
  id: string;
  path: string;
}

export interface RoadmapLayout {
  nodes: RoadmapNode[];
  edges: RoadmapEdge[];
  width: number;
  height: number;
}

const NODE_WIDTH = 210;
const NODE_HEIGHT = 78;
const HORIZONTAL_GAP = 58;
const VERTICAL_GAP = 104;
const OUTER_PADDING = 54;

export function buildRoadmapLayout(
  skills: SkillResponse[],
  links: SkillPrerequisiteLink[],
): RoadmapLayout {
  if (skills.length === 0) return { nodes: [], edges: [], width: 0, height: 0 };

  const byId = new Map(skills.map((skill) => [skill.id, skill]));
  const incoming = new Map(skills.map((skill) => [skill.id, 0]));
  const outgoing = new Map(skills.map((skill) => [skill.id, [] as number[]]));

  for (const link of links) {
    if (!byId.has(link.skillId) || !byId.has(link.prerequisiteSkillId)) continue;
    incoming.set(link.skillId, (incoming.get(link.skillId) ?? 0) + 1);
    outgoing.get(link.prerequisiteSkillId)?.push(link.skillId);
  }

  const rank = new Map(skills.map((skill) => [skill.id, 0]));
  const queue = skills
    .filter((skill) => incoming.get(skill.id) === 0)
    .map((skill) => skill.id);
  let visited = 0;

  while (queue.length > 0) {
    const prerequisiteId = queue.shift()!;
    visited += 1;
    for (const dependentId of outgoing.get(prerequisiteId) ?? []) {
      rank.set(dependentId, Math.max(rank.get(dependentId) ?? 0, (rank.get(prerequisiteId) ?? 0) + 1));
      incoming.set(dependentId, (incoming.get(dependentId) ?? 1) - 1);
      if (incoming.get(dependentId) === 0) queue.push(dependentId);
    }
  }

  // A cycle should be rejected by the backend; if one slips through, show the data without fabricating edges.
  if (visited !== skills.length) {
    return { nodes: [], edges: [], width: 0, height: 0 };
  }

  const levels = new Map<number, SkillResponse[]>();
  for (const skill of skills) {
    const level = rank.get(skill.id) ?? 0;
    const group = levels.get(level) ?? [];
    group.push(skill);
    levels.set(level, group);
  }

  for (const group of levels.values()) group.sort((left, right) => left.position - right.position);

  const width = Math.max(
    760,
    ...Array.from(levels.values(), (group) => OUTER_PADDING * 2 + group.length * NODE_WIDTH + Math.max(0, group.length - 1) * HORIZONTAL_GAP),
  );
  const nodes: RoadmapNode[] = [];

  for (const [level, group] of levels) {
    const rowWidth = group.length * NODE_WIDTH + (group.length - 1) * HORIZONTAL_GAP;
    const startX = (width - rowWidth) / 2;
    group.forEach((skill, index) => {
      nodes.push({
        skill,
        x: startX + index * (NODE_WIDTH + HORIZONTAL_GAP),
        y: OUTER_PADDING + level * (NODE_HEIGHT + VERTICAL_GAP),
        width: NODE_WIDTH,
        height: NODE_HEIGHT,
      });
    });
  }

  const nodeById = new Map(nodes.map((node) => [node.skill.id, node]));
  const edges = links.flatMap((link) => {
    const prerequisite = nodeById.get(link.prerequisiteSkillId);
    const dependent = nodeById.get(link.skillId);
    if (!prerequisite || !dependent) return [];

    const sourceX = prerequisite.x + prerequisite.width / 2;
    const sourceY = prerequisite.y + prerequisite.height;
    const targetX = dependent.x + dependent.width / 2;
    const targetY = dependent.y;
    const curveOffset = Math.max(36, (targetY - sourceY) / 2);

    return [{
      id: `${link.prerequisiteSkillId}-${link.skillId}`,
      path: `M ${sourceX} ${sourceY} C ${sourceX} ${sourceY + curveOffset}, ${targetX} ${targetY - curveOffset}, ${targetX} ${targetY}`,
    }];
  });

  const maxLevel = Math.max(...rank.values());
  return {
    nodes,
    edges,
    width,
    height: OUTER_PADDING * 2 + (maxLevel + 1) * NODE_HEIGHT + maxLevel * VERTICAL_GAP,
  };
}
