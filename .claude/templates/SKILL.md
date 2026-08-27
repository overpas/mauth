---
name: template-skill
description: Describe the purpose of the skill, when to invoke it
when_to_use: (non-mandatory) extra trigger text, matched together with the description
version: (non-mandatory) 1.0.0
user-invocable: (non-mandatory) false|true - default true; true exposes it as /template-skill
disable-model-invocation: (non-mandatory) false|true - default false; true means only the user may start it
allowed-tools: (non-mandatory) Read, Grep, Bash - string or list; ${CLAUDE_SKILL_DIR} and ${CLAUDE_PROJECT_DIR} expand
disallowed-tools: (non-mandatory) Write, Edit - string or list
argument-hint: (non-mandatory) <required-arg> [optional-arg]
arguments: (non-mandatory) first second - names usable as $first/$second in the body, alongside $1 and $ARGUMENTS
model: (non-mandatory) inherit|opus|sonnet|haiku|<model-id>
effort: (non-mandatory) low|medium|high|xhigh|max|<integer>
context: (non-mandatory) fork - run the skill in a forked context instead of this one
agent: (non-mandatory) <subagent-type> - run the skill in that subagent
background: (non-mandatory) false|true - run the skill in the background
shell: (non-mandatory) bash|powershell - shell used for command substitutions in the body
paths: (non-mandatory) [subdir/**] - scope the skill to a subtree; it is then listed as subdir:template-skill
hooks: (non-mandatory) hook configuration active while the skill runs
metadata: (non-mandatory) arbitrary key/value map
---

# <Template skill name>
This section is mandatory, and it describes the basic logic of the skill.

## Input
This section is mandatory, and describes the input of the skill, like user intention, certain files, specifications, 

## Output
This section is mandatory, and describes the outputs of the skill, like 

## <Content>
Create arbitrary sections and content, related to the skill
