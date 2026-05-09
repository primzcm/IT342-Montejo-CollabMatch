import assert from "node:assert/strict";
import { describe, it } from "node:test";

import { createInitialForm, getProjectIcons, getProjectMark, skillOptions } from "./projectPresentation.js";

describe("project presentation helpers", () => {
  it("creates the default project form used by the dashboard", () => {
    assert.deepEqual(createInitialForm(), {
      title: "",
      category: "FinTech",
      rolesNeeded: "",
      description: ""
    });
  });

  it("maps known categories to stable visual marks", () => {
    assert.equal(getProjectMark("FinTech"), "fin");
    assert.equal(getProjectMark("Health AI"), "health");
    assert.equal(getProjectMark("Web3 Security"), "shield");
    assert.equal(getProjectMark("Education"), "neural");
  });

  it("keeps the dashboard skill filter options available", () => {
    assert.ok(skillOptions.includes("React"));
    assert.ok(skillOptions.includes("AI"));
    assert.equal(getProjectIcons("Clean Energy").length, 3);
  });
});
