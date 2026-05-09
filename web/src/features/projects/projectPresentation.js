export const skillOptions = ["React", "Solidity", "Python", "Design", "AI", "Data"];

export function createInitialForm() {
  return {
    title: "",
    category: "FinTech",
    rolesNeeded: "",
    description: ""
  };
}

export function getProjectMark(category) {
  const normalized = category.toLowerCase();
  if (normalized.includes("fin")) {
    return "fin";
  }
  if (normalized.includes("health")) {
    return "health";
  }
  if (normalized.includes("web3") || normalized.includes("security")) {
    return "shield";
  }
  if (normalized.includes("space")) {
    return "nebula";
  }
  if (normalized.includes("energy")) {
    return "solar";
  }
  return "neural";
}

export function getProjectIcons(category) {
  const normalized = category.toLowerCase();
  if (normalized.includes("fin")) {
    return ["⌘", "◫", "◎"];
  }
  if (normalized.includes("health")) {
    return ["✚", "◔", "◉"];
  }
  if (normalized.includes("space")) {
    return ["✺", "⌁", "◐"];
  }
  if (normalized.includes("web3") || normalized.includes("security")) {
    return ["⬣", "⌲", "⬡"];
  }
  if (normalized.includes("energy")) {
    return ["✦", "◈", "⬢"];
  }
  return ["⚙", "◌", "⚗"];
}
