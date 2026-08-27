---
name: template-agent
description: What the agent does and when to spawn it - this text is what the router matches on
model: inherit|opus|sonnet|haiku|<model-id>
effort: low|medium|high|xhigh|max
tools: (non-mandatory) Read, Grep, Bash - string or list; omit to inherit all tools
---

# <Template agent name>
This section is mandatory, and it describes the role the agent takes.

## <Content>
Create arbitrary sections and content, related to the agent - conventions it must follow, boundaries it must not cross.
