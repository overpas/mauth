# AGENTS.md

## Init

Always invoke /who-am-i skill at the start of a dialog/chat/thread

## Constitution

`.specify/memory/constitution.md` holds the non-negotiable principles of the project, and it
overrules this file.
Read it before you write a spec, a plan, or code. When a task conflicts with a principle, propose an
amendment - do not work around it.

## General style

### Do

- Use ASD-STE100
- Be concise
- When presenting any information to the user, when breaking it down, you should use 1-4 base
  elements/points. It pertains to explaining what you did, explaining different options to choose,
  or anything else. Any complex piece of information should consist of 1-4 root level elements,
  which in their turn can be expanded or broken down further, if prompted or required.
- If a conversation drifts into a different topic you can reinvoke /who-am-i skill to switch role
- If you do create new files, always git add them

### Don't

- Be verbose
- Write any comments in the code

## Self-editing

When editing .md files, including this file:

- Use 1-3 sentences per entry: the gist of the matter, not the reasoning. When a change sets a
  convention, propose the edit unprompted, in the same turn.
- When creating a new skill, a subagent description, or whatever related to the agentic setup, first
  check for templates
- Only make additions to the agentic setup docs if: 1) it is required by the current setup
  explicitly; 2) you can provide strong arguments that not having them will hinder or disrupt the
  project in any way 
